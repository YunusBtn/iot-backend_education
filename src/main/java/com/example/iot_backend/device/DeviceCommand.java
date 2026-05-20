package com.example.iot_backend.device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

// Cihaza gonderilecek veya cihaz tarafindan okunacak son komutlari temsil eden JPA entity'sidir.
// Bu projede komutlar pompayi acma/kapama karari olarak kullaniliyor.
@Entity
// Entity'nin device_commands tablosuna yazilacagini ve hizli sorgu icin index kullanilacagini belirtir.
@Table(
        name = "device_commands",
        indexes = {
                // Belirli bir cihaz icin en son komutu ararken deviceId + createdAt siralamasi hiz kazandirir.
                @Index(name = "idx_device_commands_device_created",
                        columnList = "deviceId, createdAt DESC")
        }
)
// Lombok; getter, setter, equals, hashCode ve toString metotlarini uretir.
@Data
// JPA entity olustururken bos constructor'a ihtiyac duyar.
@NoArgsConstructor
// Tum alanlari alan constructor, servis icinde tek satirda komut nesnesi kurmayi kolaylastirir.
@AllArgsConstructor
public class DeviceCommand {

    // Pompayi calistirmak icin kullanilan standart komut degeri.
    public static final String ACTION_PUMP_ON = "pump_on";
    // Pompayi durdurmak icin kullanilan standart komut degeri.
    public static final String ACTION_PUMP_OFF = "pump_off";
    // Komutun ML modeli tarafindan uretildigini belirtir.
    public static final String SOURCE_MODEL = "model";
    // Komutun kullanici/manuel mudahale ile verildigini belirtir.
    public static final String SOURCE_MANUAL = "manual";

    // Her komut kaydinin benzersiz veritabani kimligidir.
    @Id
    // ID degerini veritabaninin otomatik artan kolon mekanizmasi uretir.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Komutun hangi fiziksel cihaza ait oldugunu belirtir.
    private String deviceId;

    // Uygulanacak aksiyon: pump_on veya pump_off.
    private String action;

    // Komut gerekcesi uzun olabilecegi icin TEXT kolon tipi kullanilir.
    @Column(columnDefinition = "TEXT")
    private String reason;

    // Komutun kaynagi: model karari mi, manuel karar mi.
    private String source;
    // Komutun backend tarafinda olusturuldugu zaman.
    private Instant createdAt;
}
