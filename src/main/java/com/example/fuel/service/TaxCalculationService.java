package com.example.fuel.service;

import com.example.fuel.api.dto.FuelTaxCalculateRequest;
import com.example.fuel.api.dto.FuelTaxCalculateResponse;
import com.example.fuel.api.dto.FuelTaxHistoryItem;
import com.example.fuel.domain.FuelTaxCalculation;
import com.example.fuel.domain.TaxJurisdiction;
import com.example.fuel.domain.TaxJurisdictionRepository;
import com.example.fuel.exception.BusinessValidationException;
import com.example.fuel.exception.JurisdictionNotFoundException;
import com.example.fuel.repository.FuelTaxCalculationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaxCalculationService {
    private final TaxJurisdictionRepository taxJurisdictionRepository;
    private final FuelTaxCalculationRepository calculationRepository;

    @Transactional
    public FuelTaxCalculateResponse calculateTax(FuelTaxCalculateRequest fuelTaxCalculateRequest) {
        validateRequest(fuelTaxCalculateRequest);

        TaxJurisdiction jurisdiction = taxJurisdictionRepository
                .findActiveByCode(fuelTaxCalculateRequest.getJurisdictionCode(), LocalDate.now())
                .orElseThrow(()-> new JurisdictionNotFoundException("Jurisdiction not active: " + fuelTaxCalculateRequest.getJurisdictionCode()));
        // formula - tax=quantity*baseRate

        BigDecimal tax = fuelTaxCalculateRequest.getFuelQuantity()
                .multiply(jurisdiction.getBaseRate())
                .setScale(4, RoundingMode.HALF_UP);

        FuelTaxCalculation calculation = new FuelTaxCalculation.builder()
                .shipmentId(fuelTaxCalculateRequest.getShipmentId())
                .jurisdiction(jurisdiction)
                .fuelQuantity(fuelTaxCalculateRequest.getFuelQuantity())
                .pricePerGallon(fuelTaxCalculateRequest.getPricePerGallon())
                .calculatedTax(tax)
                .calculatedOn(LocalDateTime.now())
                .build();

        calculationRepository
                .save(calculation);
        log.info("Calculated tax for jurisdiction:{} in {}:{} " + fuelTaxCalculateRequest.getShipmentId(),jurisdiction.getCode(),tax);
        return FuelTaxCalculateResponse.builder()
                .shipmentId(calculation.getShipmentId())
                .jurisdictionCode(jurisdiction.getCode())
                .fuelQuantity(calculation.getFuelQuantity())
                .pricePerGallon(calculation.getPricePerGallon())
                .calculatedTax(calculation.getCalculatedTax())
                .calculatedOn(calculation.getCalculatedOn())
                .build();

    }
    @Transactional
    public List<FuelTaxHistoryItem> getTaxHistory(String shipmentId) {
        if(shipmentId == null || shipmentId.isBlank()){
            throw new BusinessValidationException("ShipmentId must be provided");
        }
        var list = taxJurisdictionRepository.findByShipmentIdOrderByCalculatedOnDesc(shipmentId);
        log.debug("TaxHistory for jurisdiction:{} in {}", shipmentId, list.size());
        return list.stream()
                .map(c -> FuelTaxHistoryItem.builder()
                        .jurisdictionCode(c.getJurisdiction().getCode())
                .fuelQuantity(c.getFuelQuantity())
                .pricePerGallon(c.getPricePerGallon())
                .calculatedTax(c.getCalculatedTax())
                .calculatedOn(c.getCalculatedOn())
                .build())
        .toList();
    }
 private void validateRequest(FuelTaxCalculateRequest fuelTaxCalculateRequest) {
        if (fuelTaxCalculateRequest.getFuelQuantity()== null || fuelTaxCalculateRequest.getFuelQuantity().compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessValidationException("Fuel quantity must be greater than 0");
        }
     if (fuelTaxCalculateRequest.getPricePerGallon() == null || fuelTaxCalculateRequest.getPricePerGallon().compareTo(BigDecimal.ZERO) <= 0) {
         throw new BusinessValidationException("Price per gallon must be positive");
     }
     if (fuelTaxCalculateRequest.getShipmentId() == null || fuelTaxCalculateRequest.getShipmentId().isBlank()) {
         throw new BusinessValidationException("ShipmentId is required");
     }
     if (fuelTaxCalculateRequest.getJurisdictionCode() == null || fuelTaxCalculateRequest.getJurisdictionCode().isBlank()) {
         throw new BusinessValidationException("Jurisdiction code is required");
     }
 }

}
