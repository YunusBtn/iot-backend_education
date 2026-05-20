package com.example.iot_backend.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

// Uygulama genelindeki controller hatalarini tek noktadan JSON cevabina cevirir.
// Boylece her controller'da ayri try-catch yazmak gerekmez.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // BadRequestException firlatildiginda bu metot calisir.
    @ExceptionHandler(BadRequestException.class)
    // HTTP status kodunun 400 olmasini saglar.
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(BadRequestException exception) {
        // Ortak hata formatina timestamp, status, error adi ve mesaj yerlestirilir.
        return new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                exception.getMessage()
        );
    }

    // NotFoundException firlatildiginda bu metot calisir.
    @ExceptionHandler(NotFoundException.class)
    // HTTP status kodunun 404 olmasini saglar.
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(NotFoundException exception) {
        // Aranan kaynagin bulunamadigini standart hata cevabi olarak dondurur.
        return new ApiErrorResponse(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                exception.getMessage()
        );
    }
}
