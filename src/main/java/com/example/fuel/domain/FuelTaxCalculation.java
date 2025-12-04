package com.example.fuel.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name ="fuel_tax_calculation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuelTaxCalculation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "shipment_id",nullable = false,length = 64)
    private String shipmentId;

    @NotNull
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinColumn(name= "jurisdiction_id",nullable = false)
    private TaxJurisdiction jurisdiction;

    @NotNull
    @DecimalMin(value="0.0000")
    @Column(name="fuel_quantity",nullable = false,precision = 14,scale =4)
    private BigDecimal fuelQuantity;

    @NotNull
    @DecimalMin(value="0.0000")
    @Column(name="price_per_gallon",nullable = false,precision = 14,scale =4)
    private  BigDecimal pricePerGallon;

    @NotNull
    @DecimalMin(value="0.0000")
    @Column(name="calculated_tax",nullable = false,precision = 14,scale =4)
    private BigDecimal calculatedTax;

    @NotNull
    @Column(name = "calculated_on", nullable = false)
    private LocalDateTime calculatedOn;
}
