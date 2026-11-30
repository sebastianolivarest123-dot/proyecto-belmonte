package com.belmonte.viajes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.belmonte.viajes", "com.belmonte.common"})
public class ViajesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ViajesServiceApplication.class, args);
    }
}
