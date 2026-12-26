package com.example.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ItemRequest(
    @NotBlank @Size(max = 120) String sku,
    @NotBlank @Size(max = 160) String name,
    @NotNull @Min(0) Integer quantity,
    @NotNull BigDecimal unitPrice
) {}
