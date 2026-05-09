package com.transactionsystem.infrastructure.persistence;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 启用实体扫描与 Spring Data JPA 仓储（范围限定在本模块 jpa 包）。
 */
@Configuration(proxyBeanMethods = false)
@EntityScan(basePackageClasses = com.transactionsystem.infrastructure.persistence.jpa.UserEntity.class)
@EnableJpaRepositories(basePackageClasses = com.transactionsystem.infrastructure.persistence.jpa.UserRepository.class)
public class InfrastructurePersistenceConfiguration {
}
