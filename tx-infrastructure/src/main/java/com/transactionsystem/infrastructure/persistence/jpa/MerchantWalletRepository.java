package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** 商户钱包仓储。 */
public interface MerchantWalletRepository extends JpaRepository<MerchantWalletEntity, Long> {
}
