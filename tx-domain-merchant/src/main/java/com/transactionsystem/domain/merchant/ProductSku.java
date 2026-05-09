package com.transactionsystem.domain.merchant;

import com.transactionsystem.domain.shared.Money;

import java.util.Objects;

/**
 * 商户侧的 SKU 报价：单价在历史订单中保持不变（调价不影响既往订单快照）。
 * <p>使用普通不可变类而非 {@code record}，避免在低版本/Java 语言服务下的语法误报。</p>
 */
public final class ProductSku {

    private final Long merchantId;
    private final String sku;
    private final Money unitPrice;

    public ProductSku(Long merchantId, String sku, Money unitPrice) {
        if (merchantId == null || merchantId <= 0) {
            throw new IllegalArgumentException("merchantId invalid");
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku required");
        }
        this.merchantId = merchantId;
        this.sku = sku;
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
    }

    public Long merchantId() {
        return merchantId;
    }

    public String sku() {
        return sku;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    /** 计算指定数量的行总金额（单价 × 数量）。 */
    public Money lineTotal(long quantity) {
        return unitPrice.multiply(quantity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ProductSku that = (ProductSku) o;
        return merchantId.equals(that.merchantId) && sku.equals(that.sku) && unitPrice.equals(that.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(merchantId, sku, unitPrice);
    }

    @Override
    public String toString() {
        return "ProductSku[merchantId=" + merchantId + ", sku=" + sku + ", unitPrice=" + unitPrice + "]";
    }
}
