package com.example.fuel.api.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuelTaxCalculateResponse {
    private String shipmentId;
    private String jurisdictionCode;
    private BigDecimal fuelQuantity;
    private BigDecimal pricePerGallon;
    private BigDecimal calculatedTax;
    private LocalDateTime calculatedOn;
}
