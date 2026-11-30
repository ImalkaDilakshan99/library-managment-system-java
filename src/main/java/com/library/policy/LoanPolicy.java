package com.library.policy;

import com.library.model.Member;

/**
 * Defines borrowing rules such as maximum concurrent loans and loan duration.
 */
public interface LoanPolicy {

    int getMaxLoans();

    int getLoanPeriodDays();

    default boolean canBorrow(Member member, int currentActiveLoans) {
        return member != null && member.isActive() && currentActiveLoans < getMaxLoans();
    }

    static LoanPolicy standard() {
        return new LoanPolicy() {
            @Override
            public int getMaxLoans() {
                return 5;
            }

            @Override
            public int getLoanPeriodDays() {
                return 14;
            }
        };
    }
}
