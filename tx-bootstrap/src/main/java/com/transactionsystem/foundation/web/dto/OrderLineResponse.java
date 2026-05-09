package com.transactionsystem.foundation.web.dto;

import com.transactionsystem.domain.order.OrderLine;

import java.math.BigDecimal;

/** 订单行 REST 视图。 */
public record OrderLineResponse(String sku,
                                long quantity,
                                BigDecimal unitPrice,
                                BigDecimal lineTotal,
                                String currency) {

    public static OrderLineResponse fromDomain(OrderLine line) {
        String currencyCode = line.unitPrice().currency().name();
        return new OrderLineResponse(
                line.sku(),
                line.quantity(),
                line.unitPrice().value(),
                line.lineTotal().value(),
                currencyCode);
    }
}
