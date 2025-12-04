package com.example.fuel.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tax_jurisdiction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxJurisdiction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "code", nullable = false,unique = true,length = 32)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false,length = 128)
    private  String  name;

    @NotNull
    @DecimalMin( value = "0.0000")
    @Column(name = "base_rate",nullable = false,precision = 10,scale = 4)
    private BigDecimal baseRate;

    @NotNull
    @Column(name = "effective_date",nullable = false)
    private LocalDate effectiveDate;
}


