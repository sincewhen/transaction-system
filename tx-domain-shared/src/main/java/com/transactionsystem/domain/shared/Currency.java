package com.transactionsystem.domain.shared;

/**
 * 系统支持的币种枚举及小数位数定义。
 */
public enum Currency {
    CNY(2);

    /** 金额缩放时使用的小数位数。 */
    private final int decimalPlaces;

    Currency(int decimalPlaces) {
        this.decimalPlaces = decimalPlaces;
    }

    /** 返回币种金额小数位数（用于 Money 缩放）。 */
    public int decimalPlaces() {        return decimalPlaces;
    }
}
