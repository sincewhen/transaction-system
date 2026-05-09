package com.transactionsystem.domain.order;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** {@link OrderLine} 参数校验单测。 */
class OrderLineTest {

    @Test
    void rejectsNonPositiveQuantity() {
        Money unit = Money.of(BigDecimal.ONE, Currency.CNY);
        assertThrows(IllegalArgumentException.class,
                () -> new OrderLine("sku", 0, unit, Money.of(BigDecimal.TEN, Currency.CNY)));
    }
}
