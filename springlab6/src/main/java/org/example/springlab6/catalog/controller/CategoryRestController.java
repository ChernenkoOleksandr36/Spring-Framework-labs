package org.example.springlab6.catalog.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.springlab6.catalog.dto.CategoryRequest;
import org.example.springlab6.catalog.model.Category;
import org.example.springlab6.catalog.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.springlab6.catalog.dto.CategoryWithProductsRequest;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Категорії", description = "CRUD-операції над ієрархією категорій каталогу")
public class CategoryRestController {

    private final CatalogService catalogService;

    public CategoryRestController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(summary = "Отримати всі категорії", description = "Повертає список усіх категорій або дочірніх категорій для заданого parentId.")
    @ApiResponse(responseCode = "200", description = "Список категорій отримано")
    public ResponseEntity<List<Category>> getAll(
            @Parameter(description = "Опціональний фільтр за ID батьківської категорії")
            @RequestParam(required = false) Long parentId) {
        return ResponseEntity.ok(parentId != null
                ? catalogService.getSubcategories(parentId)
                : catalogService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати категорію за ID", description = "Повертає одну категорію за її ідентифікатором.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Категорію знайдено"),
            @ApiResponse(responseCode = "404", description = "Категорію не знайдено")
    })
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getCategoryOrThrow(id));
    }

    @PostMapping
    @Operation(summary = "Створити категорію", description = "Створює нову кореневу або вкладену категорію.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Категорію створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації")
    })
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest request) {
        if (request.getParentId() != null) {
            catalogService.getCategoryOrThrow(request.getParentId());
        }
        Category created = catalogService.saveCategory(new Category(null, request.getName(), request.getParentId()));
        return ResponseEntity.created(URI.create("/api/categories/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити категорію", description = "Оновлює назву та батьківську категорію.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Категорію оновлено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації"),
            @ApiResponse(responseCode = "404", description = "Категорію не знайдено")
    })
    public ResponseEntity<Category> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        catalogService.getCategoryOrThrow(id);
        Category updated = catalogService.saveCategory(new Category(id, request.getName(), request.getParentId()));
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити категорію", description = "Каскадно видаляє категорію, її підкатегорії та товари.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Категорію видалено"),
            @ApiResponse(responseCode = "404", description = "Категорію не знайдено")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        catalogService.getCategoryOrThrow(id);
        catalogService.deleteCategoryCascade(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/with-products")
    @Operation(
            summary = "Транзакційно створити категорію з товарами",
            description = "Створює нову категорію та всі передані товари в межах однієї транзакції (@Transactional). "
                    + "При помилці в будь-якому товарі вся операція відкочується (ROLLBACK)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Категорію та товари успішно створено (COMMIT)"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації — транзакцію відкочено (ROLLBACK)")
    })
    public ResponseEntity<Category> createWithProducts(@RequestBody CategoryWithProductsRequest request) {
        Category created = catalogService.createCategoryWithProducts(request);
        return ResponseEntity.created(URI.create("/api/categories/" + created.getId())).body(created);
    }

    @GetMapping("/roots")
    @Operation(summary = "Отримати кореневі категорії (@Query JPQL)",
            description = "Повертає категорії верхнього рівня (parent_id IS NULL) через JPQL-запит у @Query.")
    @ApiResponse(responseCode = "200", description = "Список кореневих категорій отримано")
    public ResponseEntity<List<Category>> getRoots() {
        return ResponseEntity.ok(catalogService.getRootCategories());
    }

    @GetMapping("/search")
    @Operation(summary = "Пошук категорій за назвою (@NamedQuery JPQL)",
            description = "Використовує іменований JPQL-запит Category.findByNameKeywordNamed.")
    @ApiResponse(responseCode = "200", description = "Результати пошуку отримано")
    public ResponseEntity<List<Category>> searchByName(@RequestParam String keyword) {
        return ResponseEntity.ok(catalogService.searchCategoriesByNameNamed(keyword));
    }
}
