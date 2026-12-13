package org.example.springlab5.catalog.service;

import org.example.springlab5.catalog.config.PriceFormatter;
import org.example.springlab5.catalog.dto.JsonPatchOperation;
import org.example.springlab5.catalog.dto.PageResponse;
import org.example.springlab5.catalog.model.Category;
import org.example.springlab5.catalog.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.example.springlab5.catalog.dto.CategoryWithProductsRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CatalogService {
    @Autowired
    void setPriceFormatter(PriceFormatter priceFormatter);

    String getLastTrace();

    String formatPrice(double price);

    List<Category> getAllCategories();

    List<Category> getSubcategories(Long parentId);

    Optional<Category> getCategoryById(Long id);

    List<Product> getProductsByCategory(Long categoryId);

    List<Product> getAllProducts();

    List<Category> getBreadcrumbs(Long categoryId);

    Category saveCategory(Category category);

    void deleteCategoryCascade(Long id);

    Product saveProduct(Product product);

    void deleteProduct(Long id);

    String getPriceTier(double price);

    Product getProductOrThrow(Long id);

    Category getCategoryOrThrow(Long id);

    PageResponse<Product> findProductsFiltered(String name, Long categoryId,
                                               Double minPrice, Double maxPrice,
                                               int page, int size);

    Product updateProduct(Long id, Product updated);

    Product mergePatchProduct(Long id, Map<String, Object> patchFields);

    Product jsonPatchProduct(Long id, List<JsonPatchOperation> operations);

    Category createCategoryWithProducts(CategoryWithProductsRequest request);
}
