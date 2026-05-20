package com.example.iot_backend.common;

import java.time.Instant;

// API hata cevaplarinin ortak formatidir.
// Controller'lar hata firlattiginda GlobalExceptionHandler bu record'u JSON olarak dondurur.
public record ApiErrorResponse(
        // Hatanin backend tarafinda olustugu zaman.
        Instant timestamp,
        // HTTP durum kodu; ornegin 400 veya 404.
        int status,
        // HTTP durumunun kisa adi; ornegin Bad Request veya Not Found.
        String error,
        // Kullaniciya veya gelistiriciye hatanin nedenini anlatan mesaj.
        String message
) {
}
