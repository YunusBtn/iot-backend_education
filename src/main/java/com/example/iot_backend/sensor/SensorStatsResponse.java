package com.example.iot_backend.sensor;

// Sensor verileri icin ozet istatistik cevabidir.
// Dashboard ekraninda ortalama, minimum, maksimum ve son kayit gibi bilgileri tek cevapta sunar.
public record SensorStatsResponse(
        // Toplam kac sensor okumasinin kayitli oldugunu gosterir.
        long count,
        // Tum kayitlarin ortalama sicaklik degeridir.
        Double averageTemperatureCelsius,
        // Tum kayitlarin ortalama nem degeridir.
        Double averageHumidityPercent,
        // Kaydedilmis en dusuk sicaklik degeridir.
        Double minTemperatureCelsius,
        // Kaydedilmis en yuksek sicaklik degeridir.
        Double maxTemperatureCelsius,
        // Kaydedilmis en dusuk nem degeridir.
        Double minHumidityPercent,
        // Kaydedilmis en yuksek nem degeridir.
        Double maxHumidityPercent,
        // En guncel sensor okumasini da cevapta tasir.
        SensorReading latestReading
) {
}
