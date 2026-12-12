package org.example.springlab4.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запит на створення або оновлення категорії")
public class CategoryRequest {

    @NotBlank(message = "Назва категорії не може бути порожньою")
    @Schema(description = "Назва категорії", example = "Смартфони")
    private String name;

    @Schema(description = "ID батьківської категорії (null для кореневої)", example = "5", nullable = true)
    private Long parentId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
}
