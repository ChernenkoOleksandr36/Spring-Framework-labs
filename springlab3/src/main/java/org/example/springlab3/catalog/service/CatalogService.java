package org.example.springlab3.catalog.service;

import org.example.springlab3.catalog.config.OperationTrace;
import org.example.springlab3.catalog.config.PriceFormatter;
import org.example.springlab3.catalog.model.Category;
import org.example.springlab3.catalog.model.Product;
import org.example.springlab3.catalog.repository.CategoryRepository;
import org.example.springlab3.catalog.repository.ProductRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CatalogService {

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
    public CatalogService(CategoryRepository categoryRepository,
                          ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Autowired
    public void setPriceFormatter(PriceFormatter priceFormatter) {
        this.priceFormatter = priceFormatter;
    }

    private void recordAction(String action) {
        // Щоразу створюється новий екземпляр OperationTrace (prototype)
        OperationTrace trace = traceProvider.getObject();
        this.lastTrace = trace.describe(action);
    }

    public String getLastTrace() {
        return lastTrace;
    }

    public String formatPrice(double price) {
        return priceFormatter.format(price);
    }

    // --- Сценарії Гостя ---

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getSubcategories(Long parentId) {
        return categoryRepository.findByParentId(parentId);
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /** Будує шлях ("хлібні крихти") від кореня до поточної категорії */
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

    public Category saveCategory(Category category) {
        validator.validateName(category.getName());
        boolean isNew = (category.getId() == null);
        Category saved = categoryRepository.save(category);
        recordAction((isNew ? "Створено" : "Оновлено") + " категорію: " + saved.getName());
        return saved;
    }

    public void deleteCategoryCascade(Long id) {
        // Рекурсивно видаляємо дочірні категорії та товари
        for (Category child : categoryRepository.findByParentId(id)) {
            deleteCategoryCascade(child.getId());
        }
        productRepository.deleteByCategoryId(id);
        categoryRepository.deleteById(id);
        recordAction("Видалено категорію ID=" + id);
    }

    public Product saveProduct(Product product) {
        validator.validateName(product.getName());
        validator.validatePrice(product.getPrice());
        boolean isNew = (product.getId() == null);
        Product saved = productRepository.save(product);
        recordAction((isNew ? "Створено" : "Оновлено") + " товар: " + saved.getName());
        return saved;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        recordAction("Видалено товар ID=" + id);
    }

    public String getPriceTier(double price) {
        if (price < 15000) {
            return "BUDGET";
        } else if (price < 27000) {
            return "STANDARD";
        } else {
            return "PREMIUM";
        }
    }
}
