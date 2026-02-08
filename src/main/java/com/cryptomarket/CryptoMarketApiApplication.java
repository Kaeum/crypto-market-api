package com.cryptomarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CryptoMarketApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CryptoMarketApiApplication.class, args);
    }

}
