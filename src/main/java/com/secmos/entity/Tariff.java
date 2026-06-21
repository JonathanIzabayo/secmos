package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tariffs")
public class Tariff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tariff_id")
    private Long tariffId;

    @Column(name = "price_per_kwh", nullable = false)
    private Double pricePerKwh;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "is_current")
    private boolean current = false;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Default constructor
    public Tariff() {}

    // Constructor
    public Tariff(Long tariffId, Double pricePerKwh, LocalDate effectiveDate, boolean current, User createdBy) {
        this.tariffId = tariffId;
        this.pricePerKwh = pricePerKwh;
        this.effectiveDate = effectiveDate;
        this.current = current;
        this.createdBy = createdBy;
    }

    // Getters
    public Long getTariffId() {
        return tariffId;
    }

    public Double getPricePerKwh() {
        return pricePerKwh;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public boolean isCurrent() {
        return current;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    // Setters
    public void setTariffId(Long tariffId) {
        this.tariffId = tariffId;
    }

    public void setPricePerKwh(Double pricePerKwh) {
        this.pricePerKwh = pricePerKwh;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}