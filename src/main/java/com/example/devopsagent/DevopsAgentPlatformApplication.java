package com.example.devopsagent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.devopsagent.mapper")
public class DevopsAgentPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(DevopsAgentPlatformApplication.class, args);
    }
}
