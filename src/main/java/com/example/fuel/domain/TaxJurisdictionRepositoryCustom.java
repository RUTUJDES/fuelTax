package com.example.fuel.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaxJurisdictionRepositoryCustom {
    Optional<TaxJurisdiction> findByCode(String code, LocalDate date);
    List<TaxJurisdiction> findByRateRange(BigDecimal minRate, BigDecimal maxRate);
}
