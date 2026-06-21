package com.secmos.dto;

import java.util.List;

public class ChartDataDto {
    private List<String> labels;
    private List<Double> values;
    private List<Double> secondaryValues;

    // Default constructor
    public ChartDataDto() {}

    // Constructor with all fields
    public ChartDataDto(List<String> labels, List<Double> values, List<Double> secondaryValues) {
        this.labels = labels;
        this.values = values;
        this.secondaryValues = secondaryValues;
    }

    // Getters and Setters
    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<Double> getValues() {
        return values;
    }

    public void setValues(List<Double> values) {
        this.values = values;
    }

    public List<Double> getSecondaryValues() {
        return secondaryValues;
    }

    public void setSecondaryValues(List<Double> secondaryValues) {
        this.secondaryValues = secondaryValues;
    }
}