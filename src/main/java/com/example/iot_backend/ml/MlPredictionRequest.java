package com.example.iot_backend.ml;

// ML servisine gonderilecek tahmin istegi govdesidir.
// Backend bu DTO'yu JSON'a cevirip /predict endpoint'ine yollar.
public record MlPredictionRequest(
        // Modelin tahmin yaparken kullandigi sicaklik girdisi.
        Double temperatureCelsius,
        // Modelin tahmin yaparken kullandigi nem girdisi.
        Double humidityPercent
) {
}
