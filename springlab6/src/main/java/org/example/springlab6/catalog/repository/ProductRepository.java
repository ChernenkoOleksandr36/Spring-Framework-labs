package org.example.springlab6.catalog.repository;

import org.example.springlab6.catalog.model.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends CrudRepository<Product, Long> {

    @Override
    List<Product> findAll();

    // 5.2) Методи пошуку/видалення, згенеровані Spring Data JPA за назвою
    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByNameContainingIgnoreCase(String name);

    void deleteByCategoryId(Long categoryId);

    // 5.1.1) JPQL-запит через анотацію @Query
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice ORDER BY p.price ASC")
    List<Product> findByPriceRange(@Param("minPrice") double minPrice,
                                   @Param("maxPrice") double maxPrice);

    // 5.1.2) JPQL-запит через @NamedQuery ("Product.findByCategoryNameNamed")
    List<Product> findByCategoryNameNamed(@Param("categoryName") String categoryName);
}