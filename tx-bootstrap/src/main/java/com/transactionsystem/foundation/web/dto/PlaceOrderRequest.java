package com.transactionsystem.foundation.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** 下单请求体。 */
public record PlaceOrderRequest(@NotNull Long userId,
                                @NotNull Long merchantId,
                                @NotBlank String sku,
                                @Positive long quantity) {
}
