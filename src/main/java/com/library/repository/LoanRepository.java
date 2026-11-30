package com.library.repository;

import com.library.model.Loan;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Loan} entities.
 */
public interface LoanRepository {

    Loan save(Loan loan);

    Optional<Loan> findById(int id);

    List<Loan> findActiveByMemberId(int memberId);

    List<Loan> findAll();
}
