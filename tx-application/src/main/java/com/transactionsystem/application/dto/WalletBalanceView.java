package com.transactionsystem.application.dto;

import java.math.BigDecimal;

/**
 * 钱包余额对外视图（API / DTO）。
 *
 * @param ownerId 用户或商户 ID
 * @param balance 当前余额
 * @param currency 币种代码
 */
public record WalletBalanceView(Long ownerId, BigDecimal balance, String currency) {}
