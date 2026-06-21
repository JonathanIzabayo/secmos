package com.secmos.repository;

import com.secmos.entity.Tariff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TariffRepository extends JpaRepository<Tariff, Long> {
    
    // Use this method name - findByCurrentTrue (NOT findByIsCurrentTrue)
    Optional<Tariff> findByCurrentTrue();
    
    // Alternative using JPQL query
    @Query("SELECT t FROM Tariff t WHERE t.current = true")
    Optional<Tariff> findActiveTariff();
}