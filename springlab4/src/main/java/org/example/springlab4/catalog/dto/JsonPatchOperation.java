package org.example.springlab4.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Операція часткового оновлення у форматі JSON Patch (RFC 6902)")
public class JsonPatchOperation {

    @Schema(description = "Тип операції (replace, remove)", example = "replace")
    private String op;

    @Schema(description = "JSON Pointer до поля (/name, /price, /categoryId)", example = "/price")
    private String path;

    @Schema(description = "Нове значення поля", example = "25999.0")
    private Object value;

    public String getOp() { return op; }
    public void setOp(String op) { this.op = op; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }
}
