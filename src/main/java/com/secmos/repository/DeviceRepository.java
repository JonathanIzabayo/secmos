package com.secmos.repository;

import com.secmos.entity.Device;
import com.secmos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByUserAndIsActiveTrue(User user);
    List<Device> findByUser(User user);
}