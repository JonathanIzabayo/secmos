package com.secmos.repository;

import com.secmos.entity.BillReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BillReferenceRepository extends JpaRepository<BillReference, Long> {
    Optional<BillReference> findByReferenceNumber(String referenceNumber);
    Optional<BillReference> findByBillMonth(String billMonth);
    boolean existsByReferenceNumber(String referenceNumber);
}