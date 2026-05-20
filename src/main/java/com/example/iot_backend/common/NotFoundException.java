package com.example.iot_backend.common;

// Aranan kaynak veritabaninda veya harici serviste bulunamadiginda kullanilan exception'dir.
// GlobalExceptionHandler bu hatayi HTTP 404 Not Found cevabina cevirir.
public class NotFoundException extends RuntimeException {

    // Hata mesaji ust sinifa aktarilir; ortak hata cevabinda bu mesaj gosterilir.
    public NotFoundException(String message) {
        super(message);
    }
}
