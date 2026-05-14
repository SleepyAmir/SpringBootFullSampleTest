package com.company.springbootfullsample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SpringBootFullSampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootFullSampleApplication.class, args);
    }

}
