package com.example.fuel.api.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxJurisdictionDto {
    private String code;
    private String name;
    private BigDecimal baseRate;
    private LocalDateTime effectiveDate;
}
