package com.transactionsystem.domain.order;

import com.transactionsystem.domain.shared.Money;

/**
 * 订单明细行：SKU、数量、单价与行小计。
 */
public record OrderLine(String sku, long quantity, Money unitPrice, Money lineTotal) {

    public OrderLine {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
    }
}
