package com.example.iot_backend.ml;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Optional;

// Harici ML servisiyle HTTP uzerinden konusan istemci sinifidir.
// Sensor verilerini modele gonderir ve modelden sulama tahmini almaya calisir.
@Component
public class MlPredictionClient {

    // ML servisine erisimde hata olursa bunu loglamak icin kullanilir.
    private static final Logger log = LoggerFactory.getLogger(MlPredictionClient.class);

    // Spring'in modern HTTP istemcisidir; POST istegi atmak icin kullanilir.
    private final RestClient restClient;

    // ML servisinin adresi ve timeout degerleri application.properties dosyasindan okunur.
    public MlPredictionClient(
            @Value("${ml.service.url}") String baseUrl,
            @Value("${ml.service.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${ml.service.read-timeout-ms:3000}") int readTimeoutMs
    ) {
        // Timeout ayarlari, ML servisi cevap vermezse backend'in sonsuza kadar beklemesini engeller.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        // RestClient, verilen baseUrl ile kurulur; sonraki isteklerde sadece endpoint yolu yazilir.
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    // Sicaklik ve nem degerlerini ML servisine gonderip tahmin sonucu almaya calisir.
    public Optional<PredictionResult> predict(double temperatureCelsius, double humidityPercent) {
        // ML servisinin bekledigi JSON govdesi bu record ile olusturulur.
        MlPredictionRequest payload = new MlPredictionRequest(temperatureCelsius, humidityPercent);
        try {
            // POST /predict istegi atilir, cevap JSON'u PredictionResult sinifina deserialize edilir.
            PredictionResult result = restClient.post()
                    .uri("/predict")
                    .body(payload)
                    .retrieve()
                    .body(PredictionResult.class);
            // Cevap null degilse Optional icinde doner; null ise Optional.empty olur.
            return Optional.ofNullable(result);
        } catch (RestClientException ex) {
            // ML servisi kapaliysa veya ag hatasi varsa uygulama patlamaz; sadece tahmin bos doner.
            log.warn("ML servisine ulasilamadi: {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
