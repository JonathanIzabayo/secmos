package com.secmos.service;

import com.secmos.entity.BillReference;
import com.secmos.repository.BillReferenceRepository;
import com.secmos.util.ReferenceNumberGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class BillReferenceService {

    @Autowired
    private BillReferenceRepository billReferenceRepository;

    /**
     * Create a new bill reference
     */
    @Transactional
    public BillReference createBillReference(String billMonth, Double totalCost, Double totalEnergy) {
        String referenceNumber = ReferenceNumberGenerator.generateReferenceNumberForMonth(
            Integer.parseInt(billMonth.split("-")[0]),
            Integer.parseInt(billMonth.split("-")[1])
        );
        
        BillReference billReference = new BillReference(
            referenceNumber,
            billMonth,
            totalCost,
            totalEnergy,
            "PENDING"
        );
        
        return billReferenceRepository.save(billReference);
    }

    /**
     * Get bill reference by reference number
     */
    public Optional<BillReference> findByReferenceNumber(String referenceNumber) {
        return billReferenceRepository.findByReferenceNumber(referenceNumber);
    }

    /**
     * Get bill reference by bill month
     */
    public Optional<BillReference> findByBillMonth(String billMonth) {
        return billReferenceRepository.findByBillMonth(billMonth);
    }

    /**
     * Mark bill as paid
     */
    @Transactional
    public BillReference markAsPaid(String referenceNumber) {
        BillReference billReference = billReferenceRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new RuntimeException("Bill reference not found"));
        
        billReference.setStatus("PAID");
        billReference.setPaidAt(LocalDateTime.now());
        
        return billReferenceRepository.save(billReference);
    }

    /**
     * Check if reference number exists
     */
    public boolean exists(String referenceNumber) {
        return billReferenceRepository.existsByReferenceNumber(referenceNumber);
    }
}