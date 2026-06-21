package com.secmos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SecmosApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecmosApplication.class, args);
        System.out.println("========================================");
        System.out.println("SECMOS Started Successfully!");
        System.out.println("Access at: http://localhost:8080/login");
        System.out.println("Default Admin: admin@secmos.com / admin123");
        System.out.println("========================================");
    }
}