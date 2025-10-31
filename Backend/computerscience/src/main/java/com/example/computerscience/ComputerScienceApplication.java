package com.example.computerscience;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring Boot应用启动类
 * 临时禁用JPA自动配置以解决启动问题
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.example.computerscience.repository")
public class ComputerScienceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComputerScienceApplication.class, args);
    }

}