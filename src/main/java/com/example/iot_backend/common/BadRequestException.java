package com.example.iot_backend.common;

// Kullanici hatali veya eksik veri gonderdiginde firlatilan ozel runtime exception'dir.
// GlobalExceptionHandler bu hatayi HTTP 400 Bad Request cevabina cevirir.
public class BadRequestException extends RuntimeException {

    // Hata mesaji ust sinifa aktarilir; boylece exception.getMessage() ile okunabilir.
    public BadRequestException(String message) {
        super(message);
    }
}
