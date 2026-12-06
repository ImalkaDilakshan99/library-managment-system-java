
package com.library.repository;

import com.library.model.Fine;
import java.util.List;
import java.util.Optional;

public interface FineRepository {

    boolean addFine(Fine fine);

    boolean updateFine(Fine fine);

    Optional<Fine> findFineById(String fineId);

    List<Fine> findAllFines();

    List<Fine> findFinesByMemberId(String memberId);

}
