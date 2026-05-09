package com.transactionsystem.application.dto;

import java.math.BigDecimal;

/**
 * 充值成功后的结果及幂等序列化格式（写入 idempotency_records.payload）。
 */
public record DepositResult(Long userId, BigDecimal balanceAfter, String currency) {

    /** 压缩为管道分隔字符串以便幂等落库。 */
    public static String toPayload(DepositResult r) {        return r.userId + "|" + r.balanceAfter.toPlainString() + "|" + r.currency;
    }

    /** 从幂等表读取的字符串还原结果。 */
    public static DepositResult fromPayload(String payload) {        String[] p = payload.split("\\|");
        return new DepositResult(Long.parseLong(p[0]), new BigDecimal(p[1]), p[2]);
    }
}
