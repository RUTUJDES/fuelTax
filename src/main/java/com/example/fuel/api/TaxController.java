package com.example.fuel.api;

import com.example.fuel.api.dto.FuelTaxCalculateRequest;
import com.example.fuel.api.dto.FuelTaxCalculateResponse;
import com.example.fuel.api.dto.FuelTaxHistoryItem;
import com.example.fuel.api.dto.TaxJurisdictionDto;
import com.example.fuel.domain.TaxJurisdiction;
import com.example.fuel.domain.TaxJurisdictionRepository;
import com.example.fuel.service.TaxCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/tax/fuel")
public class TaxController {
    private final TaxCalculationService taxCalculationService;
    private final TaxJurisdictionRepository taxJurisdictionRepository;

    @PostMapping("/calculate")
    public ResponseEntity<FuelTaxCalculateResponse> calculate(@Valid @RequestBody FuelTaxCalculateRequest fuelTaxCalculateRequest) {
        return ResponseEntity.ok(taxCalculationService.calculateTax(fuelTaxCalculateRequest));
    }
    @GetMapping("/history/{shipmentId}")
    public ResponseEntity<List<FuelTaxHistoryItem>> getHistory(@PathVariable String shipmentId) {
        return ResponseEntity.ok(taxCalculationService.getTaxHistory(shipmentId));
    }
    @GetMapping("/jurisdictions")
    public ResponseEntity<List<TaxJurisdictionDto>> jurisdictions() {
        List<TaxJurisdictionDto> list =  taxJurisdictionRepository.findAll().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(list);
    }
    private TaxJurisdictionDto toDto(TaxJurisdiction taxJurisdiction) {
        return TaxJurisdictionDto.builder()
                .code(taxJurisdiction.getCode())
                .name(taxJurisdiction.getName())
                .baseRate(taxJurisdiction.getBaseRate())
                .effectiveDate(LocalDateTime.from(taxJurisdiction.getEffectiveDate()))
                .build();
    }

}

