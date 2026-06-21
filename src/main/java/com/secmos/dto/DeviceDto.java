package com.secmos.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class DeviceDto {
    
    private Long deviceId;
    
    @NotBlank(message = "Device name is required")
    private String deviceName;
    
    @NotBlank(message = "Category is required")
    private String category;
    
    @NotNull(message = "Power rating is required")
    @Min(value = 1, message = "Power rating must be at least 1 watt")
    private Double powerWatts;
    
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity = 1;
    
    private String status = "ON";

    // Default constructor
    public DeviceDto() {}

    // Constructor with all fields
    public DeviceDto(Long deviceId, String deviceName, String category, Double powerWatts, Integer quantity, String status) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.category = category;
        this.powerWatts = powerWatts;
        this.quantity = quantity;
        this.status = status;
    }

    // Getters and Setters
    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getPowerWatts() {
        return powerWatts;
    }

    public void setPowerWatts(Double powerWatts) {
        this.powerWatts = powerWatts;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}