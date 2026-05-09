package com.transactionsystem.domain.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** {@link Money} 值对象行为单测。 */
class MoneyTest {

    @Test
    void addAndSubtract_sameCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), Currency.CNY);
        Money b = Money.of(new BigDecimal("3.50"), Currency.CNY);
        assertEquals(0, a.add(b).value().compareTo(new BigDecimal("13.50")));
        assertEquals(0, a.subtract(Money.of(new BigDecimal("4.00"), Currency.CNY)).value().compareTo(new BigDecimal("6.00")));
    }

    @Test
    void multiply_quantity() {
        Money unit = Money.of(new BigDecimal("9.99"), Currency.CNY);
        assertEquals(0, unit.multiply(3).value().compareTo(new BigDecimal("29.97")));
    }

    @Test
    void subtract_negativeResultRejected() {
        Money a = Money.of(BigDecimal.ONE, Currency.CNY);
        Money b = Money.of(new BigDecimal("5.00"), Currency.CNY);
        assertThrows(IllegalArgumentException.class, () -> a.subtract(b));
    }

    @Test
    void normalizesExtraScale() {
        Money m = Money.of(new BigDecimal("1.234"), Currency.CNY);
        assertEquals(0, m.value().compareTo(new BigDecimal("1.23")));
    }
}
