package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** 用户钱包仓储。 */
public interface UserWalletRepository extends JpaRepository<UserWalletEntity, Long> {
}
