package org.example.springlab6.catalog.service;

import org.example.springlab6.catalog.config.OperationTrace;
import org.example.springlab6.catalog.config.PriceFormatter;
import org.example.springlab6.catalog.model.Category;
import org.example.springlab6.catalog.model.Product;
import org.example.springlab6.catalog.repository.CategoryRepository;
import org.example.springlab6.catalog.repository.ProductRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.example.springlab6.catalog.dto.JsonPatchOperation;
import org.example.springlab6.catalog.dto.PageResponse;
import org.example.springlab6.catalog.exception.ResourceNotFoundException;
import org.example.springlab6.catalog.dto.CategoryWithProductsRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CatalogServiceImpl implements CatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // 1. Ін'єкція через СЕТЕP (singleton @Bean)
    private PriceFormatter priceFormatter;

    // 2. Ін'єкція напряму у ПОЛЕ (@Component)
    @Autowired
    private CatalogValidator validator;

    // Провайдер для отримання нового екземпляра prototype-біна при кожній операції
    @Autowired
    private ObjectProvider<OperationTrace> traceProvider;

    private String lastTrace = "Операцій ще не було";

    // 3. Ін'єкція через КОНСТРУКТОР (@Repository)
    @Autowired
    public CatalogServiceImpl(CategoryRepository categoryRepository,
                              ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Autowired
    @Override
    public void setPriceFormatter(PriceFormatter priceFormatter) {
        this.priceFormatter = priceFormatter;
    }

    private void recordAction(String action) {
        // Щоразу створюється новий екземпляр OperationTrace (prototype)
        OperationTrace trace = traceProvider.getObject();
        this.lastTrace = trace.describe(action);
    }

    @Override
    public String getLastTrace() {
        return lastTrace;
    }

    @Override
    public String formatPrice(double price) {
        return priceFormatter.format(price);
    }

    // --- Сценарії Гостя ---

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> getSubcategories(Long parentId) {
        return categoryRepository.findByParentId(parentId);
    }

    @Override
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /** Будує шлях ("хлібні крихти") від кореня до поточної категорії */
    @Override
    public List<Category> getBreadcrumbs(Long categoryId) {
        LinkedList<Category> path = new LinkedList<>();
        Long currentId = categoryId;
        while (currentId != null) {
            Optional<Category> cat = categoryRepository.findById(currentId);
            if (cat.isEmpty()) break;
            path.addFirst(cat.get());
            currentId = cat.get().getParentId();
        }
        return path;
    }

    // --- Сценарії Адміністратора ---

    @Override
    public Category saveCategory(Category category) {
        validator.validateName(category.getName());
        boolean isNew = (category.getId() == null);
        Category saved = categoryRepository.save(category);
        recordAction((isNew ? "Створено" : "Оновлено") + " категорію: " + saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public void deleteCategoryCascade(Long id) {
        // Рекурсивно видаляємо дочірні категорії та товари
        for (Category child : categoryRepository.findByParentId(id)) {
            deleteCategoryCascade(child.getId());
        }
        productRepository.deleteByCategoryId(id);
        categoryRepository.deleteById(id);
        recordAction("Видалено категорію ID=" + id);
    }

    @Override
    public Product saveProduct(Product product) {
        validator.validateName(product.getName());
        validator.validatePrice(product.getPrice());
        boolean isNew = (product.getId() == null);
        Product saved = productRepository.save(product);
        recordAction((isNew ? "Створено" : "Оновлено") + " товар: " + saved.getName());
        return saved;
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        recordAction("Видалено товар ID=" + id);
    }

    @Override
    public String getPriceTier(double price) {
        if (price < 15000) {
            return "BUDGET";
        } else if (price < 27000) {
            return "STANDARD";
        } else {
            return "PREMIUM";
        }
    }

    // --- Методи для REST API ---

    @Override
    public Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Товар з ID=" + id + " не знайдено"));
    }

    @Override
    public Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категорію з ID=" + id + " не знайдено"));
    }

    /** Фільтрація та пагінація товарів */
    @Override
    public PageResponse<Product> findProductsFiltered(String name, Long categoryId,
                                                      Double minPrice, Double maxPrice,
                                                      int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Параметр page має бути >= 0, а size > 0");
        }

        List<Product> filtered = productRepository.findAll().stream()
                .filter(p -> name == null || name.isBlank()
                        || p.getName().toLowerCase().contains(name.toLowerCase()))
                .filter(p -> categoryId == null || Objects.equals(p.getCategoryId(), categoryId))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();

        int fromIndex = page * size;
        List<Product> pageContent = fromIndex >= filtered.size()
                ? List.of()
                : filtered.subList(fromIndex, Math.min(fromIndex + size, filtered.size()));

        return new PageResponse<>(pageContent, page, size, filtered.size());
    }

    /** Повне оновлення товару (PUT) */
    @Override
    public Product updateProduct(Long id, Product updated) {
        getProductOrThrow(id);
        if (updated.getCategoryId() != null) {
            getCategoryOrThrow(updated.getCategoryId());
        }
        updated.setId(id);
        return saveProduct(updated);
    }

    /** Часткове оновлення за RFC 7386 (JSON Merge Patch) */
    @Override
    public Product mergePatchProduct(Long id, Map<String, Object> patchFields) {
        Product existing = getProductOrThrow(id);

        if (patchFields.containsKey("name")) {
            Object val = patchFields.get("name");
            if (val == null) throw new IllegalArgumentException("Назва не може бути null");
            existing.setName(val.toString());
        }
        if (patchFields.containsKey("price")) {
            Object val = patchFields.get("price");
            if (val == null) throw new IllegalArgumentException("Ціна не може бути null");
            existing.setPrice(((Number) val).doubleValue());
        }
        if (patchFields.containsKey("categoryId")) {
            Object val = patchFields.get("categoryId");
            Long catId = val != null ? ((Number) val).longValue() : null;
            Category cat = catId != null ? getCategoryOrThrow(catId) : null;
            existing.setCategory(cat);
        }

        return saveProduct(existing);
    }

    /** Часткове оновлення за RFC 6902 (JSON Patch) */
    @Override
    public Product jsonPatchProduct(Long id, List<JsonPatchOperation> operations) {
        Product existing = getProductOrThrow(id);

        for (JsonPatchOperation op : operations) {
            if (op.getOp() == null || op.getPath() == null) {
                throw new IllegalArgumentException("Поля 'op' та 'path' є обов'язковими");
            }
            switch (op.getOp().toLowerCase()) {
                case "replace" -> {
                    switch (op.getPath()) {
                        case "/name" -> existing.setName(String.valueOf(op.getValue()));
                        case "/price" -> existing.setPrice(((Number) op.getValue()).doubleValue());
                        case "/categoryId" -> {
                            Long catId = ((Number) op.getValue()).longValue();
                            existing.setCategory(getCategoryOrThrow(catId));
                        }
                        default -> throw new IllegalArgumentException("Невідомий шлях: " + op.getPath());
                    }
                }
                case "remove" -> {
                    if ("/categoryId".equals(op.getPath())) {
                        existing.setCategory(null);
                    } else {
                        throw new IllegalArgumentException("Поле " + op.getPath() + " не можна видалити");
                    }
                }
                default -> throw new IllegalArgumentException("Непідтримувана операція: " + op.getOp());
            }
        }
        return saveProduct(existing);
    }

    @Override
    @Transactional
    public Category createCategoryWithProducts(CategoryWithProductsRequest request) {
        if (request.getCategoryName() == null || request.getCategoryName().isBlank()) {
            throw new IllegalArgumentException("Назва категорії не може бути порожньою");
        }

        // 1. Зберігаємо нову категорію в БД (отримуємо згенерований ID)
        Category savedCategory = categoryRepository.save(
                new Category(null, request.getCategoryName(), request.getParentId())
        );

        // 2. Зберігаємо всі товари в межах тієї ж транзакції
        if (request.getProducts() != null) {
            for (CategoryWithProductsRequest.ProductItem item : request.getProducts()) {
                if (item.getName() == null || item.getName().isBlank()
                        || item.getPrice() == null || item.getPrice() < 0) {
                    // Помилка тут автоматично відкотить (ROLLBACK) і створену категорію, і попередні товари!
                    throw new IllegalArgumentException("Некоректні дані товару: " + item.getName());
                }
                productRepository.save(new Product(null, item.getName(), item.getPrice(), savedCategory));
            }
        }
        return savedCategory;
    }

    @Override
    public List<Category> getRootCategories() {
        return categoryRepository.findRootCategories();
    }

    @Override
    public List<Category> searchCategoriesByNameNamed(String keyword) {
        return categoryRepository.findByNameKeywordNamed(keyword);
    }

    @Override
    public List<Product> findProductsByPriceRange(double minPrice, double maxPrice) {
        return productRepository.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<Product> findProductsByCategoryNameNamed(String categoryName) {
        return productRepository.findByCategoryNameNamed(categoryName);
    }

    @Override
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
}
