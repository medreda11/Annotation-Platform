package com.monprojet.annotationplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication
public class AnnotationPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnnotationPlatformApplication.class, args);
    }

}
