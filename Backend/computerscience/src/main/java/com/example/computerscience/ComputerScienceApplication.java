package com.example.computerscience;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring Boot应用启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.computerscience")
@EntityScan(basePackages = "com.example.computerscience.entity")
public class ComputerScienceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComputerScienceApplication.class, args);
    }

}