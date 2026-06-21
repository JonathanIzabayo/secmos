package com.secmos.repository;

import com.secmos.entity.Device;
import com.secmos.entity.UsageRecord;
import com.secmos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecord, Long> {
    Optional<UsageRecord> findByDeviceAndUsageDate(Device device, LocalDate date);
    
    List<UsageRecord> findByDevice_UserAndUsageDateBetweenOrderByUsageDateAsc(User user, LocalDate start, LocalDate end);
    
    @Query("SELECT SUM(u.energyKwh) FROM UsageRecord u WHERE u.device.user = :user AND u.usageDate BETWEEN :start AND :end")
    Double sumEnergyByUserAndDateRange(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);
    
    @Query("SELECT SUM(u.estimatedCost) FROM UsageRecord u WHERE u.device.user = :user AND u.usageDate BETWEEN :start AND :end")
    Double sumCostByUserAndDateRange(@Param("user") User user, @Param("start") LocalDate start, @Param("end") LocalDate end);
    
    @Query("SELECT SUM(u.energyKwh) FROM UsageRecord u WHERE u.device = :device AND u.usageDate BETWEEN :start AND :end")
    Double sumEnergyByDeviceAndDateRange(@Param("device") Device device, @Param("start") LocalDate start, @Param("end") LocalDate end);
}