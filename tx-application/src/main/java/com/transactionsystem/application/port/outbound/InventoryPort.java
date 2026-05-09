package com.transactionsystem.application.port.outbound;

import com.transactionsystem.domain.merchant.Inventory;

import java.util.Optional;

/**
 * 库存聚合持久化。
 */
public interface InventoryPort {

    Optional<Inventory> find(Long merchantId, String sku);

    Inventory save(Inventory inventory);}
