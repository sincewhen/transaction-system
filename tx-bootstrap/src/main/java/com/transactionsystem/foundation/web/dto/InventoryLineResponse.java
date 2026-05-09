package com.transactionsystem.foundation.web.dto;

import java.math.BigDecimal;

/** 单行库存对外展示（SKU、数量、单价、币种）。 */
public record InventoryLineResponse(String sku, long quantity, BigDecimal unitPrice, String currency) {

    /** 从应用层读模型转换。 */
    public static InventoryLineResponse fromView(com.transactionsystem.application.port.outbound.InventoryLineView view) {
        return new InventoryLineResponse(view.sku(), view.quantity(), view.unitPrice(), view.currency());
    }
}
