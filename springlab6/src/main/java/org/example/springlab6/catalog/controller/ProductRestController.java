package org.example.springlab6.catalog.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.springlab6.catalog.dto.JsonPatchOperation;
import org.example.springlab6.catalog.dto.PageResponse;
import org.example.springlab6.catalog.dto.ProductRequest;
import org.example.springlab6.catalog.model.Product;
import org.example.springlab6.catalog.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.springlab6.catalog.model.Category;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Товари", description = "CRUD-операції, фільтрація, пагінація та часткове оновлення товарів")
public class ProductRestController {

    private final CatalogService catalogService;

    public ProductRestController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(
            summary = "Отримати список товарів",
            description = "Повертає сторінку товарів із підтримкою фільтрації за назвою, категорією та діапазоном цін, а також пагінації."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список товарів успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри пагінації")
    })
    public ResponseEntity<PageResponse<Product>> getAll(
            @Parameter(description = "Пошук за частиною назви товару") @RequestParam(required = false) String name,
            @Parameter(description = "Фільтр за ID категорії") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Мінімальна ціна") @RequestParam(required = false) Double minPrice,
            @Parameter(description = "Максимальна ціна") @RequestParam(required = false) Double maxPrice,
            @Parameter(description = "Номер сторінки (з 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Кількість елементів на сторінці") @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(
                catalogService.findProductsFiltered(name, categoryId, minPrice, maxPrice, page, size)
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Отримати товар за ID",
            description = "Повертає детальну інформацію про один товар за його унікальним ідентифікатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар знайдено"),
            @ApiResponse(responseCode = "404", description = "Товар із вказаним ID не знайдено")
    })
    public ResponseEntity<Product> getById(
            @Parameter(description = "Ідентифікатор товару", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getProductOrThrow(id));
    }

    @PostMapping
    @Operation(
            summary = "Створити новий товар",
            description = "Додає новий товар до каталогу, перевіряючи валідність полів та існування категорії."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Товар успішно створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних"),
            @ApiResponse(responseCode = "404", description = "Вказану категорію не знайдено")
    })
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        Category category = catalogService.getCategoryOrThrow(request.getCategoryId());
        Product created = catalogService.saveProduct(
                new Product(null, request.getName(), request.getPrice(), category)
        );
        return ResponseEntity.created(URI.create("/api/products/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Повністю оновити товар",
            description = "Замінює всі поля існуючого товару новими значеннями."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар успішно оновлено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних"),
            @ApiResponse(responseCode = "404", description = "Товар або категорію не знайдено")
    })
    public ResponseEntity<Product> update(
            @Parameter(description = "ID товару для оновлення") @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        Category category = catalogService.getCategoryOrThrow(request.getCategoryId());
        Product updated = catalogService.updateProduct(
                id, new Product(id, request.getName(), request.getPrice(), category)
        );
        return ResponseEntity.ok(updated);
    }

    @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
    @Operation(
            summary = "Частково оновити товар (RFC 7386 — JSON Merge Patch)",
            description = "Оновлює лише передані поля товару (name, price, categoryId). Заголовок Content-Type: application/merge-patch+json."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар частково оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректні значення полів"),
            @ApiResponse(responseCode = "404", description = "Товар або категорію не знайдено")
    })
    public ResponseEntity<Product> mergePatch(
            @Parameter(description = "ID товару") @PathVariable Long id,
            @RequestBody Map<String, Object> patchFields) {
        return ResponseEntity.ok(catalogService.mergePatchProduct(id, patchFields));
    }

    @PatchMapping(value = "/{id}", consumes = "application/json-patch+json")
    @Operation(
            summary = "Частково оновити товар (RFC 6902 — JSON Patch)",
            description = "Застосовує масив операцій (replace, remove) до полів товару. Заголовок Content-Type: application/json-patch+json."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Операції JSON Patch успішно застосовано"),
            @ApiResponse(responseCode = "400", description = "Некоректна операція або шлях"),
            @ApiResponse(responseCode = "404", description = "Товар або категорію не знайдено")
    })
    public ResponseEntity<Product> jsonPatch(
            @Parameter(description = "ID товару") @PathVariable Long id,
            @RequestBody List<JsonPatchOperation> operations) {
        return ResponseEntity.ok(catalogService.jsonPatchProduct(id, operations));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Видалити товар",
            description = "Видаляє товар із каталогу за його ідентифікатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Товар успішно видалено"),
            @ApiResponse(responseCode = "404", description = "Товар із вказаним ID не знайдено")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID товару для видалення") @PathVariable Long id) {
        catalogService.getProductOrThrow(id);
        catalogService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/price-range")
    @Operation(summary = "Пошук товарів за діапазоном цін (@Query JPQL)",
            description = "Повертає товари, ціна яких потрапляє в діапазон [minPrice, maxPrice], використовуючи JPQL-запит у @Query.")
    @ApiResponse(responseCode = "200", description = "Список товарів отримано")
    public ResponseEntity<List<Product>> findByPriceRange(
            @RequestParam double minPrice,
            @RequestParam double maxPrice) {
        return ResponseEntity.ok(catalogService.findProductsByPriceRange(minPrice, maxPrice));
    }

    @GetMapping("/search/by-category-name")
    @Operation(summary = "Пошук товарів за назвою категорії (@NamedQuery JPQL)",
            description = "Використовує іменований JPQL-запит Product.findByCategoryNameNamed через зв'язок @ManyToOne.")
    @ApiResponse(responseCode = "200", description = "Список товарів отримано")
    public ResponseEntity<List<Product>> findByCategoryName(@RequestParam String categoryName) {
        return ResponseEntity.ok(catalogService.findProductsByCategoryNameNamed(categoryName));
    }

    @GetMapping("/search/by-name")
    @Operation(summary = "Пошук товарів за назвою (Derived Query Method)",
            description = "Використовує автоматично згенерований метод Spring Data JPA findByNameContainingIgnoreCase.")
    @ApiResponse(responseCode = "200", description = "Список товарів отримано")
    public ResponseEntity<List<Product>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(catalogService.searchProductsByName(name));
    }
}



