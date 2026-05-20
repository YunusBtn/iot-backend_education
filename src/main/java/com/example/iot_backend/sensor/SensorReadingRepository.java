package com.example.iot_backend.sensor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// SensorReading entity'si icin veritabani erisim katmanidir.
// JpaRepository temel CRUD islemlerini hazir verir: save, findById, findAll, deleteAll vb.
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    // Spring Data JPA metot adindan sorgu uretir.
    // Tum kayitlari once olcum zamanina, esitlikte id'ye gore yeniden eskiye siralar.
    List<SensorReading> findAllByOrderByMeasuredAtDescIdDesc();

    // En son sensor okumasini getirir; kayit yoksa Optional.empty doner.
    Optional<SensorReading> findTopByOrderByMeasuredAtDescIdDesc();
}
