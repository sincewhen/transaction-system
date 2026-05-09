package com.transactionsystem.domain.merchant;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@link ProductSku} 行金额计算单测。 */
class ProductSkuTest {

    @Test
    void lineTotal_calculated() {
        ProductSku sku = new ProductSku(9L, "ABC", Money.of(new BigDecimal("2.50"), Currency.CNY));
        assertEquals(0, sku.lineTotal(4).value().compareTo(new BigDecimal("10.00")));
    }
}
