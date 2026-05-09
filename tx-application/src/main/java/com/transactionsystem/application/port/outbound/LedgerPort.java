package com.transactionsystem.application.port.outbound;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * 账本网关：追加流水与结算期聚合查询。
 */
public interface LedgerPort {

    /** 写入用户充值账本分录。 */
    void appendUserDeposit(Long userId, BigDecimal amount, String currencyCode, Instant occurredAt);

    /** 下单成功后写入用户扣款与商户收入两条逻辑分录（具体实现见适配器）。 */
    void appendOrderSettlement(Long userId, Long merchantId, BigDecimal userDebit, BigDecimal merchantCredit,
                               String currencyCode, Long orderId, Instant occurredAt);

    /** 订单金额汇总；半开区间 [fromInclusive, toExclusive)。 */
    BigDecimal sumOrderTotalsBetween(Long merchantId, Instant fromInclusive, Instant toExclusive);

    /** 账本销售收入汇总；半开区间 [fromInclusive, toExclusive)。 */
    BigDecimal sumMerchantSalesBetween(Long merchantId, Instant fromInclusive, Instant toExclusive);

    /** 参与过交易的商户 ID 列表（用于日终逐商户对账）。 */
    List<Long> listMerchantIds();
}
