package com.example.wallet.repo;

import com.example.wallet.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepo extends JpaRepository<Device, Long> {
    Device findByDeviceId(String deviceId);

    List<Device> findByUserId(Long userId);

}
