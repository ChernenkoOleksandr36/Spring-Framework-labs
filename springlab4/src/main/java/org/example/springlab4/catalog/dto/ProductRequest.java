package org.example.springlab4.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Запит на створення або повне оновлення товару")
public class ProductRequest {

    @NotBlank(message = "Назва товару не може бути порожньою")
    @Schema(description = "Назва товару", example = "BOSCH KGN39VI306")
    private String name;

    @NotNull(message = "Ціна обов'язкова")
    @PositiveOrZero(message = "Ціна не може бути від'ємною")
    @Schema(description = "Ціна товару в гривнях", example = "28999.00")
    private Double price;

    @NotNull(message = "ID категорії обов'язковий")
    @Schema(description = "Ідентифікатор категорії", example = "3")
    private Long categoryId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
