package com.kundansai.nl2sql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Entry point for the NL2SQL service.
 *
 * <p>The service converts natural-language questions into safe, read-only SQL,
 * executes them against a configured datasource, and returns the result set as JSON.
 */
@EnableCaching
@SpringBootApplication
public class Nl2SqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(Nl2SqlApplication.class, args);
    }
}
