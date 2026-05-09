package com.transactionsystem.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 单日单商户对账结果：订单汇总金额 vs 账本销售收入。
 *
 * @param matched true 表示差额为零
 * @param delta 订单合计减账本合计
 */
public record SettlementDayReport(LocalDate businessDay, long merchantId, String currency,
                                  boolean matched,
                                  BigDecimal salesFromOrders,
                                  BigDecimal creditsFromLedger,
                                  BigDecimal delta) {}
