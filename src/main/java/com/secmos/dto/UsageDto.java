package com.secmos.dto;

import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

public class UsageDto {
    
    @NotNull(message = "Device is required")
    private Long deviceId;
    
    @NotNull(message = "Date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate usageDate;
    
    @NotNull(message = "Hours used is required")
    @Min(value = 0, message = "Hours must be 0 or more")
    private Double hoursUsed;

    // Default constructor
    public UsageDto() {}

    // Constructor with fields
    public UsageDto(Long deviceId, LocalDate usageDate, Double hoursUsed) {
        this.deviceId = deviceId;
        this.usageDate = usageDate;
        this.hoursUsed = hoursUsed;
    }

    // Getters
    public Long getDeviceId() {
        return deviceId;
    }

    public LocalDate getUsageDate() {
        return usageDate;
    }

    public Double getHoursUsed() {
        return hoursUsed;
    }

    // Setters
    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setUsageDate(LocalDate usageDate) {
        this.usageDate = usageDate;
    }

    public void setHoursUsed(Double hoursUsed) {
        this.hoursUsed = hoursUsed;
    }
}