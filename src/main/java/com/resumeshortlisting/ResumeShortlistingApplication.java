package com.resumeshortlisting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ResumeShortlistingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeShortlistingApplication.class, args);
    }
}