
package com.library.repository;

import com.library.model.Loan;
import java.util.List;
import java.util.Optional;

public interface LoanRepository {

    boolean addLoan(Loan loan);

    boolean updateLoan(Loan loan);

    Optional<Loan> findLoanById(String loanId);

    List<Loan> findAllLoans();

    List<Loan> findLoansByMemberId(String memberId);

    List<Loan> findActiveLoans();

}
