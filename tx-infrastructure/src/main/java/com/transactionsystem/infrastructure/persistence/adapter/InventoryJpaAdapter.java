package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.InventoryPort;
import com.transactionsystem.domain.merchant.Inventory;
import com.transactionsystem.infrastructure.persistence.PersistenceSupport;
import com.transactionsystem.infrastructure.persistence.jpa.InventoryEntity;
import com.transactionsystem.infrastructure.persistence.jpa.InventoryRepository;
import com.transactionsystem.infrastructure.persistence.jpa.ProductSkuId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * {@link InventoryPort} 实现：库存行的加载与乐观锁更新。
 */
@Component
public class InventoryJpaAdapter implements InventoryPort {

    private final InventoryRepository inventoryRepository;

    public InventoryJpaAdapter(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public Optional<Inventory> find(Long merchantId, String sku) {
        ProductSkuId id = new ProductSkuId(merchantId, sku);
        return inventoryRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Inventory save(Inventory inventory) {
        ProductSkuId id = new ProductSkuId(inventory.merchantId(), inventory.sku());
        InventoryEntity entity = inventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Missing inventory row for SKU " + inventory.sku()));
        entity.setQuantity(inventory.quantity());
        InventoryEntity saved = PersistenceSupport.guardOptimisticLock(() -> inventoryRepository.saveAndFlush(entity));
        return toDomain(saved);
    }

    private Inventory toDomain(InventoryEntity entity) {
        ProductSkuId id = entity.getId();
        return new Inventory(id.getMerchantId(), id.getSku(), entity.getQuantity(), entity.getVersion());
    }
}
