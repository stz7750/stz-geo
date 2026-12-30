package it.tic.stz.geo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class StzGeoApplication {

    public static void main(String[] args) {
        SpringApplication.run(StzGeoApplication.class, args);
    }

}
