package com.transactionsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot 入口：扫描 com.transactionsystem 并启用定时任务。
 */
@SpringBootApplication(scanBasePackages = "com.transactionsystem")
@EnableScheduling
public class TransactionSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionSystemApplication.class, args);
    }
}
