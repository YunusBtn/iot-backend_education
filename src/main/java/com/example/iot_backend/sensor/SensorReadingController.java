package com.example.iot_backend.sensor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Frontend veya IoT istemcilerinin sensor okumalariyla ilgili HTTP isteklerini karsilar.
// Controller katmani istekleri alir, asil is kurallarini SensorReadingService'e devreder.
@CrossOrigin(origins = "*")
@RestController
// Bu siniftaki tum endpoint'ler /api/sensor-readings yolu altinda calisir.
@RequestMapping("/api/sensor-readings")
public class SensorReadingController {

    // Servis katmani; dogrulama, ML tahmini, veritabani kaydi ve istatistik gibi isleri yapar.
    private final SensorReadingService service;

    // Constructor injection ile Spring, gerekli servisi bu sinifa verir.
    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    // POST /api/sensor-readings endpoint'i yeni sensor okuması kaydeder.
    @PostMapping
    // Basarili kayit sonrasi HTTP 201 Created donulmesini saglar.
    @ResponseStatus(HttpStatus.CREATED)
    public SensorReading createReading(@RequestBody SensorReadingRequest request) {
        // Request body'den gelen veriyi servise gonderir ve kaydedilen entity'yi cevap olarak doner.
        return service.createReading(request);
    }

    // GET /api/sensor-readings endpoint'i sensor okumalarini listeler.
    @GetMapping
    public List<SensorReading> getReadings(
            // Query parametre olarak verilirse sadece bu cihazin kayitlari filtrelenir.
            @RequestParam(required = false) String deviceId,
            // Query parametre olarak verilirse sadece bu bitkinin kayitlari filtrelenir.
            @RequestParam(required = false) String plantName
    ) {
        // Filtreleme mantigi servis icinde yapilir; controller sadece parametreleri tasir.
        return service.getReadings(deviceId, plantName);
    }

    // GET /api/sensor-readings/{id} endpoint'i tek bir sensor kaydini getirir.
    @GetMapping("/{id}")
    public SensorReading getReading(@PathVariable Long id) {
        // Path variable olan id ile ilgili kayit aranir; yoksa servis 404 hatasi uretir.
        return service.getReading(id);
    }

    // GET /api/sensor-readings/latest endpoint'i en guncel olcumu getirir.
    @GetMapping("/latest")
    public SensorReading getLatestReading() {
        // Son kayit bulunamazsa servis NotFoundException firlatir.
        return service.getLatestReading();
    }

    // GET /api/sensor-readings/stats endpoint'i ozet istatistikleri dondurur.
    @GetMapping("/stats")
    public SensorStatsResponse getStats() {
        // Ortalama, minimum, maksimum ve son kayit bilgilerini tek response olarak alir.
        return service.getStats();
    }

    // DELETE /api/sensor-readings endpoint'i tum sensor okumalarini siler.
    @DeleteMapping
    // Silme basarili oldugunda govdesiz HTTP 204 No Content doner.
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAllReadings() {
        // Tum kayitlari temizleme isini repository'ye ulasan servis yapar.
        service.deleteAllReadings();
    }
}
