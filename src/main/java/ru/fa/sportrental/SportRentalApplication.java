package ru.fa.sportrental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения: запускает Spring-контекст системы проката спортивного инвентаря.
 */
@SpringBootApplication
public class SportRentalApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportRentalApplication.class, args);
    }
}
