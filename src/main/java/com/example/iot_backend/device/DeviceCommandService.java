package com.example.iot_backend.device;

import com.example.iot_backend.common.BadRequestException;
import com.example.iot_backend.common.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

// Cihaz komutlariyla ilgili is kurallarinin bulundugu servis sinifidir.
// Model karariyla komut yazma, manuel komut yazma ve son komutu okuma burada yapilir.
@Service
public class DeviceCommandService {

    // Uygulama loglarina debug/uyari bilgisi yazmak icin kullanilir.
    private static final Logger log = LoggerFactory.getLogger(DeviceCommandService.class);

    // Manuel komutta kabul edilen aksiyonlar sinirlandirilir; boylece hatali string'ler kaydedilmez.
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            DeviceCommand.ACTION_PUMP_ON,
            DeviceCommand.ACTION_PUMP_OFF
    );

    // DeviceCommand kayitlarini veritabanina yazmak ve okumak icin repository kullanilir.
    private final DeviceCommandRepository repository;
    // Manuel komuttan sonra modelin belirli sure komutu ezmesini engelleyen kilit suresidir.
    private final Duration manualLockDuration;

    // manualLockMinutes application.properties uzerinden okunur; verilmezse 5 dakika varsayilir.
    public DeviceCommandService(
            DeviceCommandRepository repository,
            @Value("${device.command.manual-lock-minutes:5}") int manualLockMinutes
    ) {
        this.repository = repository;
        // Negatif deger verilirse 0'a cekilir; 0 dakika manuel kilidin kapali olmasi demektir.
        this.manualLockDuration = Duration.ofMinutes(Math.max(0, manualLockMinutes));
    }

    // ML modeli bir tahmin urettiginde bu metot tahmini cihaz komutuna cevirir.
    public DeviceCommand recordModelDecision(String deviceId, Integer prediction, String reason) {
        // Cihaz id veya tahmin yoksa komut kaydetmek anlamli olmadigi icin sessizce null donulur.
        if (deviceId == null || prediction == null) {
            return null;
        }

        // Ayni cihaz icin kaydedilmis en son komut bulunur.
        Optional<DeviceCommand> latest = repository
                .findTopByDeviceIdOrderByCreatedAtDescIdDesc(deviceId);

        // Son komut manuel ise ve kilit suresi dolmadiysa model karari manuel karari ezemez.
        if (latest.isPresent() && isManualLockActive(latest.get())) {
            log.debug("Manuel kilit aktif, model komutu yazilmadi (deviceId={})", deviceId);
            return latest.get();
        }

        // Model tahmini 1 ise pompa acilir; diger durumda pompa kapatilir.
        String action = prediction == 1
                ? DeviceCommand.ACTION_PUMP_ON
                : DeviceCommand.ACTION_PUMP_OFF;

        // Uretilen model komutu veritabanina kaydedilir.
        return repository.save(new DeviceCommand(
                null,
                deviceId,
                action,
                reason,
                DeviceCommand.SOURCE_MODEL,
                Instant.now()
        ));
    }

    // Kullanici veya frontend tarafindan verilen manuel komutu kaydeder.
    public DeviceCommand recordManualOverride(String deviceId, DeviceCommandRequest request) {
        // Body veya action yoksa istek eksiktir; 400 Bad Request donulur.
        if (request == null || request.action() == null) {
            throw new BadRequestException("action is required (pump_on or pump_off)");
        }

        // Buyuk/kucuk harf farkini onlemek icin action kucuk harfe cevrilir.
        String action = request.action().toLowerCase();
        // Sadece pump_on ve pump_off kabul edilir.
        if (!ALLOWED_ACTIONS.contains(action)) {
            throw new BadRequestException("action must be one of: " + ALLOWED_ACTIONS);
        }

        // Manuel komut kaydedildiginde source alanina manual yazilir.
        return repository.save(new DeviceCommand(
                null,
                deviceId,
                action,
                request.reason(),
                DeviceCommand.SOURCE_MANUAL,
                Instant.now()
        ));
    }

    // Belirli bir cihazin en son komutunu getirir.
    public DeviceCommand getLatestCommand(String deviceId) {
        return repository.findTopByDeviceIdOrderByCreatedAtDescIdDesc(deviceId)
                // Komut bulunamazsa controller tarafina 404 olarak yansiyacak hata firlatilir.
                .orElseThrow(() -> new NotFoundException(
                        "No command found for device: " + deviceId));
    }

    // Manuel kilidin hala aktif olup olmadigini hesaplar.
    private boolean isManualLockActive(DeviceCommand command) {
        // Son komut manuel degilse kilit yoktur.
        if (!DeviceCommand.SOURCE_MANUAL.equals(command.getSource())) {
            return false;
        }

        // Kilit suresi 0 ise manuel kilit ozelligi devre disi kabul edilir.
        if (manualLockDuration.isZero()) {
            return false;
        }

        // Komut zamani yoksa guvenli hesap yapilamayacagi icin kilit yok sayilir.
        Instant createdAt = command.getCreatedAt();
        if (createdAt == null) {
            return false;
        }

        // Komutun uzerinden gecen sure kilit suresinden kucukse manuel kilit aktiftir.
        return Duration.between(createdAt, Instant.now()).compareTo(manualLockDuration) < 0;
    }
}
