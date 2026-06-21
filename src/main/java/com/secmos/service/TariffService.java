package com.secmos.service;

import com.secmos.entity.Tariff;
import com.secmos.entity.User;
import com.secmos.repository.TariffRepository;
import com.secmos.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TariffService {

    @Autowired
    private TariffRepository tariffRepository;

    public Tariff getCurrentTariff() {
        // Try findByCurrentTrue first
        Optional<Tariff> tariff = tariffRepository.findByCurrentTrue();
        
        // If not found, try the JPQL query
        if (tariff.isEmpty()) {
            tariff = tariffRepository.findActiveTariff();
        }
        
        // If still not found, create a default tariff
        if (tariff.isEmpty()) {
            throw new ResourceNotFoundException("No active tariff found. Please contact administrator to set a tariff.");
        }
        
        return tariff.get();
    }

    public List<Tariff> getAllTariffs() {
        return tariffRepository.findAll();
    }

    public Tariff getTariffById(Long tariffId) {
        return tariffRepository.findById(tariffId)
                .orElseThrow(() -> new ResourceNotFoundException("Tariff not found with ID: " + tariffId));
    }

    @Transactional
    public Tariff setNewTariff(Double pricePerKwh, User admin) {
        // Deactivate current tariff
        Optional<Tariff> currentTariffOpt = tariffRepository.findByCurrentTrue();
        if (currentTariffOpt.isPresent()) {
            Tariff currentTariff = currentTariffOpt.get();
            currentTariff.setCurrent(false);
            tariffRepository.save(currentTariff);
        }
        
        // Create new tariff
        Tariff newTariff = new Tariff();
        newTariff.setPricePerKwh(pricePerKwh);
        newTariff.setEffectiveDate(LocalDate.now());
        newTariff.setCurrent(true);
        newTariff.setCreatedBy(admin);
        
        return tariffRepository.save(newTariff);
    }

    @Transactional
    public Tariff addHistoricalTariff(Double pricePerKwh, LocalDate effectiveDate, User admin) {
        Tariff tariff = new Tariff();
        tariff.setPricePerKwh(pricePerKwh);
        tariff.setEffectiveDate(effectiveDate);
        tariff.setCurrent(false);
        tariff.setCreatedBy(admin);
        
        return tariffRepository.save(tariff);
    }

    public Double getTariffRateForDate(LocalDate date) {
        // Find tariff that was effective on or before the given date
        List<Tariff> allTariffs = tariffRepository.findAll();
        Tariff applicableTariff = null;
        
        for (Tariff tariff : allTariffs) {
            if (!tariff.getEffectiveDate().isAfter(date)) {
                if (applicableTariff == null || 
                    tariff.getEffectiveDate().isAfter(applicableTariff.getEffectiveDate())) {
                    applicableTariff = tariff;
                }
            }
        }
        
        return applicableTariff != null ? applicableTariff.getPricePerKwh() : 200.0;
    }
}