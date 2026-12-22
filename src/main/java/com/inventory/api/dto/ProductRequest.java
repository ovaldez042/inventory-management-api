package com.inventory.api.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record ProductRequest(

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    String name,

    @NotBlank(message = "El SKU es obligatorio")
    @Size(max = 50, message = "El SKU no puede superar los 50 caracteres")
    String sku,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    @Digits(integer = 10, fraction = 2, message = "El precio admite 10 enteros y 2 decimales")
    BigDecimal price,

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    Integer stock,

    @NotNull(message = "La categoria es obligatoria")
    @Positive(message = "El identificador de categoria debe ser positivo")
    Long categoryId

) {
}