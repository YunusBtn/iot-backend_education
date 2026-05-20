package com.example.iot_backend.ml;

import com.example.iot_backend.common.BadRequestException;
import com.example.iot_backend.common.NotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// ML tahminini dogrudan test etmek veya frontend'den istemek icin kullanilan controller'dir.
// Sensor kaydi olusturmadan sadece sicaklik/nem ile tahmin cevabi almak mumkundur.
@CrossOrigin(origins = "*")
@RestController
// Bu siniftaki endpoint'ler /api/predictions yolu altinda calisir.
@RequestMapping("/api/predictions")
public class PredictionController {

    // Harici ML servisine HTTP istegi atan istemci.
    private final MlPredictionClient mlPredictionClient;

    // Spring, ML istemcisini constructor ile bu controller'a verir.
    public PredictionController(MlPredictionClient mlPredictionClient) {
        this.mlPredictionClient = mlPredictionClient;
    }

    // POST /api/predictions endpoint'i manuel tahmin istegi alir.
    @PostMapping
    public PredictionResult predict(@RequestBody MlPredictionRequest request) {
        // Request body veya gerekli alanlar eksikse 400 Bad Request donulur.
        if (request == null
                || request.temperatureCelsius() == null
                || request.humidityPercent() == null) {
            throw new BadRequestException("temperatureCelsius and humidityPercent are required");
        }

        // Gecerli degerler ML istemcisine aktarilir; cevap yoksa 404 tarzi NotFoundException uretilir.
        return mlPredictionClient.predict(
                        request.temperatureCelsius(),
                        request.humidityPercent()
                )
                .orElseThrow(() -> new NotFoundException("ML servisinden tahmin alinamadi"));
    }
}
