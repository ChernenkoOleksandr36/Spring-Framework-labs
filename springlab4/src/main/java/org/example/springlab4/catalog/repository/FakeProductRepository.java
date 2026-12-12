package org.example.springlab4.catalog.repository;

import org.example.springlab4.catalog.model.Product;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FakeProductRepository implements ProductRepository {
    private final Map<Long, Product> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public FakeProductRepository() {
        // ID 3 — "Холодильники", ID 4 — "Пральні машини"
        save(new Product(null, "BOSCH KGN39VI306", 28999.00, 3L));
        save(new Product(null, "SAMSUNG RB38T676FSA", 26499.00, 3L));
        save(new Product(null, "LG F2V5HS0W", 18999.00, 4L));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return storage.values().stream()
                .filter(p -> Objects.equals(p.getCategoryId(), categoryId))
                .toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
        }
        storage.put(product.getId(), product);
        return product;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }

    @Override
    public void deleteByCategoryId(Long categoryId) {
        storage.values().removeIf(p -> Objects.equals(p.getCategoryId(), categoryId));
    }
}
