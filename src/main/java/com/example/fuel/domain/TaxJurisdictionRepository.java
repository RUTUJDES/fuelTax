package com.example.fuel.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaxJurisdictionRepository extends JpaRepository<TaxJurisdiction, Long>, TaxJurisdictionRepositoryCustom {
    Optional<TaxJurisdiction> findByCode(String code);
}
