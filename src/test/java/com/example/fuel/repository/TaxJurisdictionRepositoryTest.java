package com.example.fuel.repository;

import com.example.fuel.domain.TaxJurisdiction;
import com.example.fuel.domain.TaxJurisdictionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("h2")
class TaxJurisdictionRepositoryTest {

    @Autowired
    private TaxJurisdictionRepository repo;

    @Test
    void findActiveByCode_returnsJurisdiction() {
        // Seed test data
        repo.save(TaxJurisdiction.builder()
                .code("AZ")
                .name("Arizona")
                .baseRate(new BigDecimal("0.1800"))
                .effectiveDate(LocalDate.of(2025, 1, 1))
                .build());

        var found = repo.findActiveByCode("AZ", LocalDate.of(2025, 1, 5));
        assertTrue(found.isPresent());
        assertEquals("AZ", found.get().getCode());
    }

    @Test
    void findByRateRange_returnsCorrect() {
        repo.save(TaxJurisdiction.builder().code("L1").name("Low").baseRate(new BigDecimal("0.1000")).effectiveDate(LocalDate.now()).build());
        repo.save(TaxJurisdiction.builder().code("M1").name("Mid").baseRate(new BigDecimal("0.2000")).effectiveDate(LocalDate.now()).build());
        repo.save(TaxJurisdiction.builder().code("H1").name("High").baseRate(new BigDecimal("0.4000")).effectiveDate(LocalDate.now()).build());

        List<TaxJurisdiction> result = repo.findByRateRange(new BigDecimal("0.1500"), new BigDecimal("0.3500"));
        assertEquals(1, result.size());
        assertEquals("M1", result.get(0).getCode());
    }
}