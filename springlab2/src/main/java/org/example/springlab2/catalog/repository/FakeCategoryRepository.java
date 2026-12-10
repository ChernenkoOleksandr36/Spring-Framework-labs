package org.example.springlab2.catalog.repository;

import org.example.springlab2.catalog.model.Category;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FakeCategoryRepository implements CategoryRepository {
    private final Map<Long, Category> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public FakeCategoryRepository() {
        Category c1 = save(new Category(null, "Побутова техніка", null));
        Category c2 = save(new Category(null, "Крупна побутова техніка", c1.getId()));
        save(new Category(null, "Холодильники", c2.getId()));
        save(new Category(null, "Пральні машини", c2.getId()));
        save(new Category(null, "Електроніка", null));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        return storage.values().stream()
                .filter(c -> Objects.equals(c.getParentId(), parentId))
                .toList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            category.setId(idGenerator.getAndIncrement());
        }
        storage.put(category.getId(), category);
        return category;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
