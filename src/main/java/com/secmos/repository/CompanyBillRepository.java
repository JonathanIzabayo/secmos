package com.secmos.repository;

import com.secmos.entity.CompanyBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyBillRepository extends JpaRepository<CompanyBill, Long> {
    
    Optional<CompanyBill> findByBillMonth(String billMonth);
    
    List<CompanyBill> findAllByOrderByBillMonthDesc();
    
    @Query("SELECT SUM(cb.totalCostRwf) FROM CompanyBill cb WHERE cb.status = 'PAID'")
    Double getTotalPaidToCompany();
    
    @Query("SELECT SUM(cb.totalCostRwf) FROM CompanyBill cb WHERE cb.status = 'PENDING'")
    Double getTotalPendingToCompany();
}