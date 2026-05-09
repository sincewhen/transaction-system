package com.transactionsystem.foundation.web.dto;

import com.transactionsystem.domain.order.SalesOrder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** 订单详情 REST 负载。 */
public record OrderDetailsResponse(Long id,
                                   Long userId,
                                   Long merchantId,
                                   BigDecimal total,
                                   String currency,
                                   Instant placedAt,
                                   List<OrderLineResponse> lines) {

    public static OrderDetailsResponse fromDomain(SalesOrder order) {
        List<OrderLineResponse> mapped = order.lines().stream().map(OrderLineResponse::fromDomain).toList();
        return new OrderDetailsResponse(
                order.id(),
                order.userId(),
                order.merchantId(),
                order.total().value(),
                order.total().currency().name(),
                order.placedAt(),
                mapped);
    }
}
