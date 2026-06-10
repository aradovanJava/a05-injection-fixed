package hr.span.injection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OWASP A05:2025 - Injection: ISPRAVLJENA verzija.
 *
 * Zajednicki princip svih ispravaka: drzati PODATKE odvojene od KODA/UPITA.
 * SQL -> parametrizirano; XSS -> escaping (Thymeleaf default); OS command -> bez shella + allow-list;
 * SpEL -> uopce ne evaluiramo korisnicki unos.
 */
@SpringBootApplication
public class InjectionFixedApplication {
    public static void main(String[] args) {
        SpringApplication.run(InjectionFixedApplication.class, args);
    }
}
