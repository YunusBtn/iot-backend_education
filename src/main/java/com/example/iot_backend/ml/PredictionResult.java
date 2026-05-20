package com.example.iot_backend.ml;

// ML servisinden gelen tahmin cevabini temsil eder.
// prediction sayisal karar, message ise karar hakkindaki aciklamadir.
public record PredictionResult(
        // Modelin karari; bu projede 1 pompa ac, 0 pompa kapat gibi yorumlanir.
        Integer prediction,
        // Modelin insan tarafindan okunabilir aciklama mesaji.
        String message
) {
}
