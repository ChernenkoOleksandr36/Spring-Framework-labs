package org.example.springlab5.catalog.repository;

import org.example.springlab5.catalog.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    List<Category> findAll();
    List<Category> findByParentId(Long parentId);
    Optional<Category> findById(Long id);
    Category save(Category category);
    void deleteById(Long id);
    List<Category> findByNameContaining(String keyword);
}
