package com.example.iot_backend.sensor;

import java.time.Instant;

// Frontend veya IoT cihazindan gelen sensor okuma isteginin govdesini temsil eder.
// Record kullanildigi icin alanlar immutable olur ve getter yerine plantName() gibi metotlarla okunur.
public record SensorReadingRequest(
        // Bitki adi opsiyoneldir; bos gelirse servis varsayilan bitki adini kullanir.
        String plantName,
        // Cihaz kimligi opsiyoneldir; bos gelirse servis varsayilan sensor id'sini kullanir.
        String deviceId,
        // Sicaklik zorunludur; servis katmani null ve aralik kontrolu yapar.
        Double temperatureCelsius,
        // Nem zorunludur; servis katmani null ve 0-100 araligi kontrolu yapar.
        Double humidityPercent,
        // Olcum zamani opsiyoneldir; cihaz gondermezse backend su anki zamani kullanir.
        Instant measuredAt
) {
}
