package com.secmos.repository;

import com.secmos.entity.DeviceAnalysis;
import com.secmos.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DeviceAnalysisRepository extends JpaRepository<DeviceAnalysis, Long> {
    Optional<DeviceAnalysis> findByDeviceAndAnalysisPeriod(Device device, String period);
}