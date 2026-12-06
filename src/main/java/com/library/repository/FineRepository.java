
package com.library.repository;

import com.library.model.Fine;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface FineRepository {

    void addFine(Fine fine) throws SQLException;

    boolean updateFine(Fine fine) throws SQLException;

    Optional<Fine> findFineById(String fineId) throws SQLException;

    Optional<Fine> findByLoanId(String loanId) throws SQLException;

    List<Fine> findAllFines() throws SQLException;

    List<Fine> findByMemberId(String memberId) throws SQLException;

}
