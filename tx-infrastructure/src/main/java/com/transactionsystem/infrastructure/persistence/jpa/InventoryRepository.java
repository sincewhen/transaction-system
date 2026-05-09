package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** 库存行仓储，主键为 {@link ProductSkuId}。 */
public interface InventoryRepository extends JpaRepository<InventoryEntity, ProductSkuId> {
}
