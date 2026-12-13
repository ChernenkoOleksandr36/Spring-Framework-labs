package org.example.springlab5.catalog.repository;

import org.example.springlab5.catalog.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();
    List<Product> findByCategoryId(Long categoryId);
    Optional<Product> findById(Long id);
    Product save(Product product);
    void deleteById(Long id);
    void deleteByCategoryId(Long categoryId);
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
}
