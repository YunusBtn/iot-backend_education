package com.example.iot_backend.device;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// DeviceCommand entity'si icin veritabani islemlerini yapan repository arayuzudur.
// JpaRepository sayesinde standart kaydetme, silme ve id ile bulma metotlari hazir gelir.
public interface DeviceCommandRepository extends JpaRepository<DeviceCommand, Long> {

    // Belirli bir cihaz icin en yeni komutu getirir.
    // Spring Data JPA bu uzun metot adini SQL sorgusuna otomatik cevirir.
    Optional<DeviceCommand> findTopByDeviceIdOrderByCreatedAtDescIdDesc(String deviceId);
}
