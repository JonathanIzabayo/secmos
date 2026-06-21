package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bill_references")
public class BillReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_number", unique = true, nullable = false, length = 50)
    private String referenceNumber;

    @Column(name = "bill_month", nullable = false, length = 20)
    private String billMonth;

    @Column(name = "total_cost", nullable = false)
    private Double totalCost;

    @Column(name = "total_energy", nullable = false)
    private Double totalEnergy;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PENDING, PAID

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // Default constructor
    public BillReference() {}

    // Constructor with fields
    public BillReference(String referenceNumber, String billMonth, Double totalCost, Double totalEnergy, String status) {
        this.referenceNumber = referenceNumber;
        this.billMonth = billMonth;
        this.totalCost = totalCost;
        this.totalEnergy = totalEnergy;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getBillMonth() { return billMonth; }
    public void setBillMonth(String billMonth) { this.billMonth = billMonth; }

    public Double getTotalCost() { return totalCost; }
    public void setTotalCost(Double totalCost) { this.totalCost = totalCost; }

    public Double getTotalEnergy() { return totalEnergy; }
    public void setTotalEnergy(Double totalEnergy) { this.totalEnergy = totalEnergy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public boolean isPaid() { return "PAID".equalsIgnoreCase(status); }
}