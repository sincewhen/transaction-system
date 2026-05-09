package com.transactionsystem.domain.order;

import com.transactionsystem.domain.shared.Money;

import java.time.Instant;
import java.util.List;

/**
 * 销售订单聚合：下单完成后用于审计与对账。
 */
public final class SalesOrder {

    private final Long id;
    private final Long userId;
    private final Long merchantId;
    private final List<OrderLine> lines;
    /** 含税或标价总和（当前模型等价各单行合计）。 */
    private final Money total;
    /** 下单时间（UTC）。 */
    private final Instant placedAt;

    public SalesOrder(Long id, Long userId, Long merchantId, List<OrderLine> lines, Money total, Instant placedAt) {
        this.id = id;
        this.userId = userId;
        this.merchantId = merchantId;
        this.lines = List.copyOf(lines);
        this.total = total;
        this.placedAt = placedAt;
        if (this.lines.isEmpty()) {
            throw new IllegalArgumentException("Order requires lines");
        }
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public Long merchantId() {
        return merchantId;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public Money total() {
        return total;
    }

    public Instant placedAt() {
        return placedAt;
    }
}
