package com.bloodmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BloodMatchingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(BloodMatchingSystemApplication.class, args);
    }
}
