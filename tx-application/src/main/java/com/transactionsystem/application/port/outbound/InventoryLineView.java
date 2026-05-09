package com.transactionsystem.application.port.outbound;

import java.math.BigDecimal;

/**
 * 单行库存视图（SKU + 数量 + 单价）。
 */
public record InventoryLineView(String sku, long quantity, BigDecimal unitPrice, String currency) {}
