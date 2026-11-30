package com.library.policy;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating overdue fines.
 */
public interface FinePolicy {

    BigDecimal calculateFine(long overdueDays);

    static FinePolicy standard(BigDecimal dailyRate) {
        return overdueDays -> {
            if (overdueDays <= 0) {
                return BigDecimal.ZERO;
            }
            return dailyRate.multiply(BigDecimal.valueOf(overdueDays));
        };
    }
}
