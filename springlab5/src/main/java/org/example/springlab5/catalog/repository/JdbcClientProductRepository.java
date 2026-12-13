package org.example.springlab5.catalog.repository;

import org.example.springlab5.catalog.model.Product;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcClientProductRepository implements ProductRepository {

    private final JdbcClient jdbcClient;

    public JdbcClientProductRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            String sql = "INSERT INTO products (name, price, category_id) VALUES (:name, :price, :categoryId)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcClient.sql(sql)
                    .param("name", product.getName())
                    .param("price", product.getPrice())
                    .param("categoryId", product.getCategoryId())
                    .update(keyHolder, "id");

            if (keyHolder.getKey() != null) {
                product.setId(keyHolder.getKey().longValue());
            }
            return product;
        } else {
            String sql = "UPDATE products SET name = :name, price = :price, category_id = :categoryId WHERE id = :id";
            jdbcClient.sql(sql)
                    .param("name", product.getName())
                    .param("price", product.getPrice())
                    .param("categoryId", product.getCategoryId())
                    .param("id", product.getId())
                    .update();
            return product;
        }
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jdbcClient.sql("SELECT id, name, price, category_id FROM products WHERE id = :id")
                .param("id", id)
                .query(Product.class)
                .optional();
    }

    @Override
    public List<Product> findAll() {
        return jdbcClient.sql("SELECT id, name, price, category_id FROM products ORDER BY id")
                .query(Product.class)
                .list();
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return jdbcClient.sql("SELECT id, name, price, category_id FROM products WHERE category_id = :catId ORDER BY id")
                .param("catId", categoryId)
                .query(Product.class)
                .list();
    }

    @Override
    public List<Product> findByPriceBetween(double minPrice, double maxPrice) {
        return jdbcClient.sql("SELECT id, name, price, category_id FROM products WHERE price BETWEEN :min AND :max ORDER BY price")
                .param("min", minPrice)
                .param("max", maxPrice)
                .query(Product.class)
                .list();
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("DELETE FROM products WHERE id = :id")
                .param("id", id)
                .update();
    }

    @Override
    public void deleteByCategoryId(Long categoryId) {
        jdbcClient.sql("DELETE FROM products WHERE category_id = :catId")
                .param("catId", categoryId)
                .update();
    }
}