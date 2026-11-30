package com.belmonte.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.belmonte.auth", "com.belmonte.common"})
public class AuthUsersServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthUsersServiceApplication.class, args);
    }
}
