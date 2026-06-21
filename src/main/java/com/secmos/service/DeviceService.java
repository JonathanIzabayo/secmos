package com.secmos.service;

import com.secmos.dto.DeviceDto;
import com.secmos.entity.Device;
import com.secmos.entity.User;
import com.secmos.repository.DeviceRepository;
import com.secmos.exception.ResourceNotFoundException;
import com.secmos.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    public List<Device> getUserDevices(User user) {
        return deviceRepository.findByUserAndIsActiveTrue(user);
    }

    public List<Device> getAllActiveDevices() {
        return deviceRepository.findAll().stream()
                .filter(Device::getIsActive)
                .collect(Collectors.toList());  // FIXED: .toList() → .collect(Collectors.toList())
    }

    public Device getDeviceById(Long deviceId, User user) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + deviceId));
        
        // FIXED: Role comparison as String
        if (!device.getUser().getUserId().equals(user.getUserId()) && !"ADMIN".equals(user.getRole())) {
            throw new UnauthorizedException("You don't have permission to access this device");
        }
        return device;
    }

    @Transactional
    public Device addDevice(DeviceDto deviceDto, User user) {
        Device device = new Device();  // FIXED: Removed builder pattern
        device.setUser(user);
        device.setDeviceName(deviceDto.getDeviceName());
        device.setCategory(deviceDto.getCategory());
        device.setPowerWatts(deviceDto.getPowerWatts());
        device.setQuantity(deviceDto.getQuantity() != null ? deviceDto.getQuantity() : 1);
        device.setStatus(deviceDto.getStatus());  // FIXED: Status is now String, not Enum
        device.setIsActive(true);
        
        return deviceRepository.save(device);
    }

    @Transactional
    public Device updateDevice(Long deviceId, DeviceDto deviceDto, User user) {
        Device device = getDeviceById(deviceId, user);
        
        device.setDeviceName(deviceDto.getDeviceName());
        device.setCategory(deviceDto.getCategory());
        device.setPowerWatts(deviceDto.getPowerWatts());
        device.setQuantity(deviceDto.getQuantity() != null ? deviceDto.getQuantity() : 1);
        device.setStatus(deviceDto.getStatus());  // FIXED: Status is now String
        
        return deviceRepository.save(device);
    }

    @Transactional
    public void deactivateDevice(Long deviceId, User user) {
        Device device = getDeviceById(deviceId, user);
        device.setIsActive(false);
        deviceRepository.save(device);
    }

    @Transactional
    public void activateDevice(Long deviceId, User user) {
        Device device = getDeviceById(deviceId, user);
        device.setIsActive(true);
        deviceRepository.save(device);
    }

    @Transactional
    public void deleteDevice(Long deviceId, User user) {
        Device device = getDeviceById(deviceId, user);
        deviceRepository.delete(device);
    }

    public Device updateDeviceStatus(Long deviceId, String status, User user) {
        Device device = getDeviceById(deviceId, user);
        device.setStatus(status);  // FIXED: Status is now String
        return deviceRepository.save(device);
    }

    public long getActiveDevicesCount() {
        return deviceRepository.findAll().stream().filter(Device::getIsActive).count();
    }

    public long getUserDevicesCount(User user) {
        return deviceRepository.findByUserAndIsActiveTrue(user).size();
    }
}