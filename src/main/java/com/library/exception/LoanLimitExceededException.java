package com.library.exception;

/**
 * Thrown when a member attempts to borrow more books than permitted by the loan policy.
 */
public class LoanLimitExceededException extends RuntimeException {

    public LoanLimitExceededException(String message) {
        super(message);
    }

    public LoanLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}
