package com.transactionsystem.foundation.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** 库存调整：SKU、正增量、新建报价时必填单价。 */
public record AdjustInventoryRequest(@NotBlank String sku,
                                     @Positive long deltaQuantity,
                                     BigDecimal unitPrice) {
}
