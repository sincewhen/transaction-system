package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * 库存表 {@code inventories}。
 */
@Entity
@Table(name = "inventories")
public class InventoryEntity {

    @EmbeddedId
    private ProductSkuId id;

    private long quantity;

    /** 库存并发版本。 */
    @Version
    private long version;

    protected InventoryEntity() {
    }

    public InventoryEntity(ProductSkuId id, long quantity) {
        this.id = id;
        this.quantity = quantity;
    }

    public ProductSkuId getId() {
        return id;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public long getVersion() {
        return version;
    }
}
