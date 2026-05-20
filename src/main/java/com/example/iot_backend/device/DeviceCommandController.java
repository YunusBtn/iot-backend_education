package com.example.iot_backend.device;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Cihaz komutlari icin HTTP endpoint'lerini tutan controller sinifidir.
// IoT cihaz veya frontend bu endpoint uzerinden son komutu okuyabilir ya da manuel komut yazabilir.
@CrossOrigin(origins = "*")
@RestController
// {deviceId} path degiskeni sayesinde her cihaz icin ayri komut yolu olusur.
@RequestMapping("/api/devices/{deviceId}/command")
public class DeviceCommandController {

    // Komut okuma/yazma ve manuel kilit gibi is kurallari servis katmanindadir.
    private final DeviceCommandService service;

    // Spring, DeviceCommandService nesnesini constructor ile enjekte eder.
    public DeviceCommandController(DeviceCommandService service) {
        this.service = service;
    }

    // GET /api/devices/{deviceId}/command endpoint'i ilgili cihazin son komutunu dondurur.
    @GetMapping
    public DeviceCommand getCommand(@PathVariable String deviceId) {
        // Cihaza ait komut yoksa servis 404 hatasi uretir.
        return service.getLatestCommand(deviceId);
    }

    // POST /api/devices/{deviceId}/command endpoint'i manuel pompa komutu kaydeder.
    @PostMapping
    public DeviceCommand setManualOverride(
            // URL'den gelen cihaz kimligi hangi cihaz icin komut yazilacagini belirler.
            @PathVariable String deviceId,
            // Body icinde action ve opsiyonel reason alanlari beklenir.
            @RequestBody DeviceCommandRequest request
    ) {
        // Manuel komut servis tarafinda dogrulanir ve veritabanina yazilir.
        return service.recordManualOverride(deviceId, request);
    }
}
