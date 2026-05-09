package com.transactionsystem.domain.merchant;

import com.transactionsystem.domain.shared.DomainException;

/**
 * 商户某 SKU 的库存聚合：入库增量与出库扣减，带并发版本。
 */
public final class Inventory {

    private final Long merchantId;
    private final String sku;
    private long quantity;
    /** 乐观锁版本，对应持久化列 version。 */
    private final long version;

    public Inventory(Long merchantId, String sku, long quantity, long version) {
        this.merchantId = merchantId;
        this.sku = sku;
        this.quantity = quantity;
        this.version = version;
    }

    public Long merchantId() {
        return merchantId;
    }

    public String sku() {
        return sku;
    }

    public long quantity() {
        return quantity;
    }

    public long version() {
        return version;
    }

    /** 入库（正向增量）。 */
    public void increase(long delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta must be positive for inbound stock");
        }
        quantity += delta;
    }

    /** 出库；库存不足时抛出 {@link InsufficientStockException}。 */
    public void decrease(long delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta must be positive");
        }
        if (quantity < delta) {
            throw new InsufficientStockException("Insufficient stock for SKU " + sku + " at merchant " + merchantId);
        }
        quantity -= delta;
    }

    /** 库存不足以出库时的领域异常。 */
    public static final class InsufficientStockException extends DomainException {
        public InsufficientStockException(String message) {
            super(message);
        }
    }
}
