package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "usage_records")
public class UsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_id")
    private Long usageId;

    @ManyToOne
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "hours_used", nullable = false)
    private Double hoursUsed;

    @Column(name = "energy_kwh", nullable = false)
    private Double energyKwh;

    @Column(name = "estimated_cost", nullable = false)
    private Double estimatedCost;

    @ManyToOne
    @JoinColumn(name = "tariff_id")
    private Tariff tariff;

    // Default constructor (REQUIRED for JPA)
    public UsageRecord() {}

    // Constructor with fields
    public UsageRecord(Long usageId, Device device, LocalDate usageDate, Double hoursUsed, 
                       Double energyKwh, Double estimatedCost, Tariff tariff) {
        this.usageId = usageId;
        this.device = device;
        this.usageDate = usageDate;
        this.hoursUsed = hoursUsed;
        this.energyKwh = energyKwh;
        this.estimatedCost = estimatedCost;
        this.tariff = tariff;
    }

    // Getters and Setters
    public Long getUsageId() {
        return usageId;
    }

    public void setUsageId(Long usageId) {
        this.usageId = usageId;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public LocalDate getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(LocalDate usageDate) {
        this.usageDate = usageDate;
    }

    public Double getHoursUsed() {
        return hoursUsed;
    }

    public void setHoursUsed(Double hoursUsed) {
        this.hoursUsed = hoursUsed;
    }

    public Double getEnergyKwh() {
        return energyKwh;
    }

    public void setEnergyKwh(Double energyKwh) {
        this.energyKwh = energyKwh;
    }

    public Double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(Double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public Tariff getTariff() {
        return tariff;
    }

    public void setTariff(Tariff tariff) {
        this.tariff = tariff;
    }
}