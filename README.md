# IoT Bitki Sensör Backend

Nem ve sıcaklık sensörü olan basit bir saksı/bitki projesi için Spring Boot backend.

## Çalıştırma

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Uygulama varsayılan olarak `http://localhost:8080` adresinde çalışır.

## Sensör Verisi Kaydetme

`POST /api/sensor-readings`

```json
{
  "plantName": "Feslegen",
  "deviceId": "esp32-1",
  "temperatureCelsius": 24.6,
  "humidityPercent": 58.2
}
```

`plantName`, `deviceId` ve `measuredAt` alanları opsiyoneldir. `temperatureCelsius` ve `humidityPercent` zorunludur.

## Verileri Okuma

Tüm ölçümler:

```http
GET /api/sensor-readings
```

Son ölçüm:

```http
GET /api/sensor-readings/latest
```

ID ile tek ölçüm:

```http
GET /api/sensor-readings/1
```

Basit istatistikler:

```http
GET /api/sensor-readings/stats
```

Cihaz veya bitki adına göre filtreleme:

```http
GET /api/sensor-readings?deviceId=esp32-1
GET /api/sensor-readings?plantName=Feslegen
```

Tüm kayıtları temizleme:

```http
DELETE /api/sensor-readings
```

Not: Bu sürüm verileri bellekte tutar. Uygulama kapanıp açılırsa kayıtlar sıfırlanır.
