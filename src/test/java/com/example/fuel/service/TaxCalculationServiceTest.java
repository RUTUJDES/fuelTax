package com.example.fuel.service;

import com.example.fuel.api.dto.FuelTaxCalculateRequest;
import com.example.fuel.domain.FuelTaxCalculation;
import com.example.fuel.domain.TaxJurisdiction;
import com.example.fuel.domain.TaxJurisdictionRepository;
import com.example.fuel.exception.BusinessValidationException;
import com.example.fuel.repository.FuelTaxCalculationRepository;
import com.example.fuel.repository.TaxJurisdictionRepositoryImpl;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaxCalculationServiceTest {

    @Mock
    private TaxJurisdictionRepository jurisdictionRepository;
    @Mock
    private FuelTaxCalculationRepository calculationRepository;

    private TaxCalculationService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        service = new TaxCalculationService(jurisdictionRepository, calculationRepository);
    }

    @Test
    void calculateTax_success() {
        var req = FuelTaxCalculateRequest.builder()
                .shipmentId("SHIP-1")
                .jurisdictionCode("CA")
                .fuelQuantity(new BigDecimal("100.00"))
                .pricePerGallon(new BigDecimal("3.999"))
                .build();

        var jur = TaxJurisdiction.builder()
                .id(1L).code("CA").name("California")
                .baseRate(new BigDecimal("0.3825"))
                .effectiveDate(LocalDate.now().minusDays(1))
                .build();

        when(jurisdictionRepository.findByCode(eq("CA"), any(LocalDate.class)))
                .thenReturn(Optional.of(jur));
        when(calculationRepository.save(any(FuelTaxCalculation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resp = service.calculateTax(req);

        assertEquals("SHIP-1", resp.getShipmentId());
        assertEquals("CA", resp.getJurisdictionCode());
        assertEquals(new BigDecimal("38.2500"), resp.getCalculatedTax()); // 100 * 0.3825
    }

    @Test
    void calculateTax_invalidQuantity() {
        var req = FuelTaxCalculateRequest.builder()
                .shipmentId("S")
                .jurisdictionCode("CA")
                .fuelQuantity(new BigDecimal("-1"))
                .pricePerGallon(new BigDecimal("3"))
                .build();

        assertThrows(BusinessValidationException.class, () -> service.calculateTax(req));
    }
}