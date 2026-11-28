package com.agence.location;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LocationVoituresApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocationVoituresApplication.class, args);
    }
}
