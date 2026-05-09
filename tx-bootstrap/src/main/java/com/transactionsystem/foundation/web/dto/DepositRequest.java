package com.transactionsystem.foundation.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** 充值请求 JSON：金额须为正。 */
public record DepositRequest(@NotNull @Positive(message = "amount must be positive") BigDecimal amount) {
}
