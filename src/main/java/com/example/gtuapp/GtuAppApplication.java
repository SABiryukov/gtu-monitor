package com.example.gtuapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GtuAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(GtuAppApplication.class, args);
    }
}