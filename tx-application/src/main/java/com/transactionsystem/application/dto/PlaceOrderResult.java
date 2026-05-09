package com.transactionsystem.application.dto;

import java.math.BigDecimal;

/**
 * 下单完成后的结果及幂等序列化格式。
 */
public record PlaceOrderResult(Long orderId, BigDecimal totalCharged, String currency, Long userId, Long merchantId,
                               String sku, long quantity) {

    /** 序列化为管道分隔文本存入幂等表。 */
    public static String toPayload(PlaceOrderResult r) {        return String.join("|",
                String.valueOf(r.orderId),
                r.totalCharged.toPlainString(),
                r.currency,
                String.valueOf(r.userId),
                String.valueOf(r.merchantId),
                r.sku,
                String.valueOf(r.quantity));
    }

    /** 解析幂等表中缓存的下单结果。 */
    public static PlaceOrderResult fromPayload(String payload) {        String[] p = payload.split("\\|", -1);
        return new PlaceOrderResult(
                Long.parseLong(p[0]),
                new BigDecimal(p[1]),
                p[2],
                Long.parseLong(p[3]),
                Long.parseLong(p[4]),
                p[5],
                Long.parseLong(p[6]));
    }
}
