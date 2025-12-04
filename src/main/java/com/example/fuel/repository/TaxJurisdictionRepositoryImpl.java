package com.example.fuel.repository;

import com.example.fuel.domain.TaxJurisdiction;
import com.example.fuel.domain.TaxJurisdictionRepositoryCustom;
import com.example.fuel.domain.QTaxJurisdiction;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class TaxJurisdictionRepositoryImpl implements TaxJurisdictionRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    // constructor injection ensures EntityManager is provided by Spring and queryFactory is initialized
    public TaxJurisdictionRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Optional<TaxJurisdiction> findActiveByCode(String code, LocalDate date) {
        var q = QTaxJurisdiction.taxJurisdiction;
        var result = queryFactory
                .selectFrom(q)
                .where(q.code.eq(code)
                        .and(q.effectiveDate.loe(date)))
                .orderBy(q.effectiveDate.desc())
                .fetchFirst();
        return Optional.ofNullable(result);
    }

    // implement missing method declared in the custom interface
    @Override
    public Optional<TaxJurisdiction> findByCode(String code, LocalDate date) {
        // delegate or implement similarly
        return findActiveByCode(code, date);
    }

    @Override
    public List<TaxJurisdiction> findByRateRange(BigDecimal minRate, BigDecimal maxRate) {
        var q = QTaxJurisdiction.taxJurisdiction;
        return queryFactory
                .selectFrom(q)
                .where(q.baseRate.goe(minRate)
                        .and(q.baseRate.loe(maxRate)))
                .fetch();
    }
}
