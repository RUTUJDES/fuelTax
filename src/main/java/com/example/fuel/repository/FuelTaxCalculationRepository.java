package com.example.fuel.repository;

import com.example.fuel.domain.FuelTaxCalculation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FuelTaxCalculationRepository extends JpaRepository<FuelTaxCalculation,Long> {
    List<FuelTaxCalculation> findByShipmentIdOrderByCalculatedOnDesc(String shipmentId);
}
