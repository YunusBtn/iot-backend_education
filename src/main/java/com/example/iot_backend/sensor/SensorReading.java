package com.example.iot_backend.sensor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

// Bu sinif veritabanindaki sensor okumalarini temsil eden JPA entity'sidir.
// Her nesne; bir bitki/sensor olcumunu, olcum zamanini ve varsa ML tahmin sonucunu tasir.
@Entity
// Tablo adini elle veriyoruz; boylece veriler sensor_readings tablosunda saklanir.
@Table(name = "sensor_readings")
// Lombok @Data getter, setter, toString, equals ve hashCode metotlarini otomatik uretir.
@Data
// JPA'nin nesne olusturabilmesi icin parametresiz constructor gerekir.
@NoArgsConstructor
// Tum alanlari alan constructor, servis katmaninda kolay nesne olusturmak icin kullanilir.
@AllArgsConstructor
public class SensorReading {

    // Primary key alanidir; her sensor kaydini benzersiz tanimlar.
    @Id
    // ID degerini veritabani otomatik artan kolon olarak uretir.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Olcumun hangi bitkiye ait oldugunu tutar; istek bos gelirse servis varsayilan deger verir.
    private String plantName;
    // Olcumu gonderen fiziksel cihaz veya sensor kimligidir.
    private String deviceId;
    // Sensorun santigrat cinsinden sicaklik olcumudur.
    private Double temperatureCelsius;
    // Sensorun yuzde cinsinden nem olcumudur.
    private Double humidityPercent;
    // Olcumun gercekte yapildigi zamandir; cihaz gondermezse servis su anki zamani yazar.
    private Instant measuredAt;
    // Bu kaydin backend tarafinda veritabanina alinma zamanidir.
    private Instant createdAt;

    // ML modelinin ham tahmin sonucudur; projede 1 genellikle pompa ac, 0 pompa kapat anlamina gelir.
    private Integer prediction;

    // Mesaj uzun olabilecegi icin TEXT kolon tipi secilir.
    @Column(columnDefinition = "TEXT")
    // ML servisinden gelen aciklama veya karar gerekcesi burada saklanir.
    private String predictionMessage;
}
