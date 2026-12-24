package com.ltm.cbcms.corporateonboardingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class CorporateOnboardingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorporateOnboardingServiceApplication.class, args);
    }

}
