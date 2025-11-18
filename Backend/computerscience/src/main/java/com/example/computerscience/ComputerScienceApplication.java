package com.example.computerscience;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring Boot应用启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.computerscience")
@EnableJpaRepositories(basePackages = "com.example.computerscience.repository")
@EntityScan(basePackages = "com.example.computerscience.entity")
public class ComputerScienceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComputerScienceApplication.class, args);
    }

}