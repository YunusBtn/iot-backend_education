package com.example.iot_backend.sensor;

import com.example.iot_backend.common.BadRequestException;
import com.example.iot_backend.common.NotFoundException;
import com.example.iot_backend.device.DeviceCommandService;
import com.example.iot_backend.ml.MlPredictionClient;
import com.example.iot_backend.ml.PredictionResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;

// Sensor okumalariyla ilgili asil is kurallarinin toplandigi servis sinifidir.
// Controller'dan gelen veriyi dogrular, ML servisine tahmin sorar ve veritabanina kaydeder.
@Service
public class SensorReadingService {

    // Istekte bitki adi gelmezse kullanilacak varsayilan ad.
    private static final String DEFAULT_PLANT_NAME = "Saksi Bitkisi";
    // Istekte cihaz id gelmezse kullanilacak varsayilan cihaz kimligi.
    private static final String DEFAULT_DEVICE_ID = "sensor-1";

    // Sensor okumalarini veritabaninda saklamak ve okumak icin kullanilir.
    private final SensorReadingRepository repository;
    // Sicaklik ve nem degerlerinden sulama tahmini almak icin ML servisine HTTP istegi atar.
    private final MlPredictionClient mlPredictionClient;
    // ML tahminine gore cihaza uygulanacak son komutu kaydeder.
    private final DeviceCommandService deviceCommandService;

    // Spring bu constructor uzerinden repository ve servis bagimliliklarini enjekte eder.
    public SensorReadingService(
            SensorReadingRepository repository,
            MlPredictionClient mlPredictionClient,
            DeviceCommandService deviceCommandService
    ) {
        this.repository = repository;
        this.mlPredictionClient = mlPredictionClient;
        this.deviceCommandService = deviceCommandService;
    }

    // Yeni bir sensor okumasini kaydeden ana metottur.
    // Akis: dogrula, ML tahmini al, SensorReading nesnesi kur, veritabanina yaz, cihaz komutu kaydet.
    public SensorReading createReading(SensorReadingRequest request) {
        // Sicaklik/nem gibi zorunlu alanlar ve mantikli araliklar kontrol edilir.
        validate(request);

        // ML servisine sicaklik ve nem gonderilir; servis cevap veremezse Optional.empty gelebilir.
        Optional<PredictionResult> prediction = mlPredictionClient.predict(
                request.temperatureCelsius(),
                request.humidityPercent()
        );

        // Cihaz id bos gelirse varsayilan id kullanilir.
        String deviceId = valueOrDefault(request.deviceId(), DEFAULT_DEVICE_ID);
        // Ayni kayit icinde tutarli zaman kullanmak icin su anki zaman bir kez alinir.
        Instant now = Instant.now();

        // Veritabanina kaydedilecek entity olusturulur.
        SensorReading reading = new SensorReading(
                // id null verilir; cunku veritabani kayit sirasinda id'yi kendisi uretir.
                null,
                // Bitki adi bos ise varsayilan bitki adi kullanilir.
                valueOrDefault(request.plantName(), DEFAULT_PLANT_NAME),
                deviceId,
                request.temperatureCelsius(),
                request.humidityPercent(),
                // Cihaz olcum zamani gondermediyse backend'in o anki zamani olcum zamani sayilir.
                request.measuredAt() == null ? now : request.measuredAt(),
                // createdAt her zaman backend'in kaydi olusturdugu andir.
                now,
                // ML tahmini varsa prediction alani doldurulur; yoksa null kalir.
                prediction.map(PredictionResult::prediction).orElse(null),
                // ML mesaji varsa kayda yazilir; servis cevap veremediyse null kalir.
                prediction.map(PredictionResult::message).orElse(null)
        );

        // Entity veritabanina kaydedilir; donen nesnede id artik doludur.
        SensorReading saved = repository.save(reading);

        // ML tahmini alindiysa bu tahmine gore pompa komutu da cihaz komutlari tablosuna yazilir.
        prediction.ifPresent(p -> deviceCommandService.recordModelDecision(
                deviceId,
                p.prediction(),
                p.message()
        ));

        // Controller'a kaydedilmis sensor okumasini dondurur.
        return saved;
    }

    // Sensor okumalarini yeniden eskiye listeler ve opsiyonel cihaz/bitki filtrelerini uygular.
    public List<SensorReading> getReadings(String deviceId, String plantName) {
        return repository.findAllByOrderByMeasuredAtDescIdDesc()
                .stream()
                // deviceId bos degilse sadece ayni cihaz kimligine sahip kayitlar kalir.
                .filter(reading -> isBlank(deviceId) || reading.getDeviceId().equalsIgnoreCase(deviceId.trim()))
                // plantName bos degilse sadece ayni bitki adina sahip kayitlar kalir.
                .filter(reading -> isBlank(plantName) || reading.getPlantName().equalsIgnoreCase(plantName.trim()))
                // Stream sonucu degistirilemeyen bir listeye cevrilir.
                .toList();
    }

    // Id ile tek bir sensor okumasini getirir.
    public SensorReading getReading(Long id) {
        return repository.findById(id)
                // Kayit yoksa ortak hata formatina donusecek NotFoundException firlatilir.
                .orElseThrow(() -> new NotFoundException("Sensor reading not found: " + id));
    }

    // Veritabanindaki en guncel sensor okumasini getirir.
    public SensorReading getLatestReading() {
        return repository.findTopByOrderByMeasuredAtDescIdDesc()
                // Hic kayit yoksa 404 cevabi uretilir.
                .orElseThrow(() -> new NotFoundException("No sensor readings recorded yet"));
    }

    // Tum sensor okumalarindan dashboard'a uygun ozet istatistik uretir.
    public SensorStatsResponse getStats() {
        // Istatistik hesaplayabilmek icin tum okumalar yeniden eskiye alinir.
        List<SensorReading> readings = repository.findAllByOrderByMeasuredAtDescIdDesc();

        // Hic veri yoksa sayi 0, hesaplanabilir alanlar null olarak doner.
        if (readings.isEmpty()) {
            return new SensorStatsResponse(0, null, null, null, null, null, null, null);
        }

        // Java'nin DoubleSummaryStatistics sinifi ortalama, min ve max'i tek geciste hesaplar.
        DoubleSummaryStatistics temperatureStats = readings.stream()
                .mapToDouble(SensorReading::getTemperatureCelsius)
                .summaryStatistics();

        // Nem degerleri icin de ayni ozet hesaplama yapilir.
        DoubleSummaryStatistics humidityStats = readings.stream()
                .mapToDouble(SensorReading::getHumidityPercent)
                .summaryStatistics();

        // Hesaplanan tum ozetler response record'una yerlestirilir.
        return new SensorStatsResponse(
                readings.size(),
                temperatureStats.getAverage(),
                humidityStats.getAverage(),
                temperatureStats.getMin(),
                temperatureStats.getMax(),
                humidityStats.getMin(),
                humidityStats.getMax(),
                getLatestReading()
        );
    }

    // Tum sensor okuma kayitlarini siler; test/demo ortaminda veriyi sifirlamak icin kullanisli.
    public void deleteAllReadings() {
        repository.deleteAll();
    }

    // Gelen request'in zorunlu alanlarini ve kabul edilebilir deger araliklarini kontrol eder.
    private void validate(SensorReadingRequest request) {
        // Body hic gonderilmediyse kullanici hatasi olarak 400 donulur.
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }

        // Sicaklik olmadan model tahmini ve istatistik anlamli olmaz.
        if (request.temperatureCelsius() == null) {
            throw new BadRequestException("temperatureCelsius is required");
        }

        // Nem olmadan model tahmini ve istatistik anlamli olmaz.
        if (request.humidityPercent() == null) {
            throw new BadRequestException("humidityPercent is required");
        }

        // Sensor veya kullanici hatalarini yakalamak icin makul sicaklik araligi belirlenir.
        if (request.temperatureCelsius() < -40 || request.temperatureCelsius() > 80) {
            throw new BadRequestException("temperatureCelsius must be between -40 and 80");
        }

        // Nem yuzde oldugu icin 0 ile 100 arasinda olmalidir.
        if (request.humidityPercent() < 0 || request.humidityPercent() > 100) {
            throw new BadRequestException("humidityPercent must be between 0 and 100");
        }
    }

    // String bos/null ise varsayilan degeri, doluysa basindaki/sonundaki bosluklari atilmis halini dondurur.
    private String valueOrDefault(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    // Null, bos string veya sadece bosluklardan olusan degerleri "blank" kabul eder.
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
