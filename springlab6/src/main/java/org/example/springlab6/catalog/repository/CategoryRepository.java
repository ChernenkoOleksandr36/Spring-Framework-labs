package org.example.springlab6.catalog.repository;

import org.example.springlab6.catalog.model.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends CrudRepository<Category, Long> {

    @Override
    List<Category> findAll();

    // 5.2) Метод пошуку, згенерований Spring Data JPA за назвою
    List<Category> findByParentId(Long parentId);

    // 5.2) Пошук за частиною назви без урахування регістру (за назвою методу)
    List<Category> findByNameContainingIgnoreCase(String keyword);

    // 5.1.1) JPQL-запит через анотацію @Query
    @Query("SELECT c FROM Category c WHERE c.parentId IS NULL ORDER BY c.id")
    List<Category> findRootCategories();

    // 5.1.2) JPQL-запит через @NamedQuery ("Category.findByNameKeywordNamed")
    List<Category> findByNameKeywordNamed(@Param("keyword") String keyword);
}