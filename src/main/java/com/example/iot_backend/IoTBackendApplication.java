package com.example.iot_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Bu anotasyon Spring Boot uygulamasinin ana giris sinifini isaretler.
// Component scan, otomatik konfigurasyon ve Spring Boot ayarlari buradan baslar.
@SpringBootApplication
public class IoTBackendApplication {

    // Java uygulamasi calistiginda ilk olarak main metodu tetiklenir.
    // SpringApplication.run, Spring konteynerini ayaga kaldirir ve web sunucusunu baslatir.
    public static void main(String[] args) {
        SpringApplication.run(IoTBackendApplication.class, args);
    }

}
