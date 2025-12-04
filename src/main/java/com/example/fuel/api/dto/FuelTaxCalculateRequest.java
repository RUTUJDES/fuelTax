package com.example.fuel.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuelTaxCalculateRequest {
    @NotBlank
    private String shipmentId;

    @NotBlank
    private String jurisdictionCode;

    @NotNull
    @DecimalMin("0.0001")
    private BigDecimal fuelQuantity;

    @NotNull
    @DecimalMin("0.0001")
    private BigDecimal pricePerGallon;
}
