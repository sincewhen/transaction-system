package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * 复合主键：(merchant_id, sku)，用于报价与库存等多处嵌入。
 */
@Embeddable
public class ProductSkuId implements Serializable {

    @Column(name = "merchant_id")
    private Long merchantId;

    @Column(name = "sku", length = 128)
    private String sku;

    protected ProductSkuId() {
    }

    public ProductSkuId(Long merchantId, String sku) {
        this.merchantId = merchantId;
        this.sku = sku;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public String getSku() {
        return sku;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ProductSkuId that = (ProductSkuId) o;
        return Objects.equals(merchantId, that.merchantId) && Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(merchantId, sku);
    }
}
