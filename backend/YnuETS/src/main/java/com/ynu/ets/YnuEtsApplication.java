package com.ynu.ets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class YnuEtsApplication {

    public static void main(String[] args) {
        SpringApplication.run(YnuEtsApplication.class, args);
    }
}