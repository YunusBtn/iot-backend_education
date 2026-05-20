package com.example.iot_backend.device;

// Manuel cihaz komutu vermek icin frontend'den gelen request govdesidir.
// Record yapisi bu iki alani kisa ve immutable bir DTO olarak tanimlar.
public record DeviceCommandRequest(
        // Kullanici tarafindan istenen aksiyon; pump_on veya pump_off olmalidir.
        String action,
        // Kullanici isterse manuel komutun nedenini burada gonderebilir.
        String reason
) {
}
