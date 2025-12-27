package com.example.computerscience;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

import java.io.File;
import java.util.TimeZone;

/**
 * Spring Boot应用启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.computerscience")
@EntityScan(basePackages = "com.example.computerscience.entity")
public class ComputerScienceApplication {

    public static void main(String[] args) {
        // 设置JVM默认时区为中国时区
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        System.out.println("JVM默认时区已设置为: " + TimeZone.getDefault().getID());
        // 加载.env文件（从项目根目录software/查找）
        try {
            // 尝试从多个位置查找.env文件
            File envFile = new File("../../.env"); // 从Backend/computerscience/向上两级到software/
            if (!envFile.exists()) {
                envFile = new File("../.env"); // 从Backend/computerscience/向上一级
            }
            if (!envFile.exists()) {
                envFile = new File(".env"); // 当前目录
            }
            
            if (envFile.exists()) {
                Dotenv dotenv = Dotenv.configure()
                    .directory(envFile.getParent())
                    .filename(".env")
                    .ignoreIfMissing()
                    .load();
                
                // 将.env文件中的变量设置为系统属性（Spring Boot会读取）
                dotenv.entries().forEach(entry -> {
                    System.setProperty(entry.getKey(), entry.getValue());
                });
                
                System.out.println("已加载.env文件: " + envFile.getAbsolutePath());
            } else {
                System.out.println("未找到.env文件，使用默认配置或系统环境变量");
            }
        } catch (Exception e) {
            System.err.println("加载.env文件失败: " + e.getMessage());
            // 继续启动，使用系统环境变量或默认配置
        }
        
        SpringApplication.run(ComputerScienceApplication.class, args);
    }

}