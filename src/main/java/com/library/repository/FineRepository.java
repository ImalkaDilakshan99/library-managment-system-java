package com.library.repository;

import com.library.model.Fine;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Fine} entities.
 */
public interface FineRepository {

    Fine save(Fine fine);

    Optional<Fine> findById(int id);

    List<Fine> findUnpaidByMemberId(int memberId);

    List<Fine> findAll();
}
