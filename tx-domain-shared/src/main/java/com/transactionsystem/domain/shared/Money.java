package com.transactionsystem.domain.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 记账用的金额值对象：与非负校验、币种一致性校验及精度缩放逻辑封装在一起。
 */
public record Money(BigDecimal value, Currency currency) {

    public Money {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(currency, "currency");
        if (value.scale() > currency.decimalPlaces()) {
            value = value.setScale(currency.decimalPlaces(), RoundingMode.HALF_UP);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Money cannot be negative");
        }
    }

    /** 指定币种下的零金额。 */
    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO.setScale(currency.decimalPlaces()), currency);
    }

    /** 由原始小数构造并四舍五入到币种小数位。 */
    public static Money of(BigDecimal raw, Currency currency) {
        return new Money(raw.setScale(currency.decimalPlaces(), RoundingMode.HALF_UP), currency);
    }

    /** 同币种相加。 */
    public Money add(Money other) {
        ensureSameCurrency(other);
        return new Money(value.add(other.value), currency);
    }

    /** 同币种相减，结果为负时抛出非法参数异常（上层可转换为业务异常）。 */
    public Money subtract(Money other) {
        ensureSameCurrency(other);
        BigDecimal result = value.subtract(other.value).setScale(currency.decimalPlaces(), RoundingMode.HALF_UP);
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Result would be negative");
        }
        return new Money(result, currency);
    }

    /** 单价乘以数量，常用于订单行金额。 */
    public Money multiply(long quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be non-negative");
        }
        BigDecimal result = value.multiply(BigDecimal.valueOf(quantity)).setScale(currency.decimalPlaces(), RoundingMode.HALF_UP);
        return new Money(result, currency);
    }

    private void ensureSameCurrency(Money other) {
        if (currency != other.currency) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }
}
