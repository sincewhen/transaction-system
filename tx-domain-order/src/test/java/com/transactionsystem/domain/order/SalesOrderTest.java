package com.transactionsystem.domain.order;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** {@link SalesOrder} 不变式单测。 */
class SalesOrderTest {

    @Test
    void rejectsEmptyLines() {
        Money total = Money.of(BigDecimal.TEN, Currency.CNY);
        assertThrows(IllegalArgumentException.class,
                () -> new SalesOrder(1L, 2L, 3L, List.of(), total, Instant.now()));
    }

    @Test
    void holdsIdentity() {
        Money unit = Money.of(new BigDecimal("3"), Currency.CNY);
        OrderLine line = new OrderLine("sku", 2, unit, Money.of(new BigDecimal("6"), Currency.CNY));
        SalesOrder order = new SalesOrder(99L, 7L, 8L, List.of(line), Money.of(new BigDecimal("6"), Currency.CNY), Instant.EPOCH);
        assertEquals(99L, order.id());
        assertEquals(1, order.lines().size());
    }
}
