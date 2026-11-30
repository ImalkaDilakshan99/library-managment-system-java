package com.library.repository;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Member} entities.
 */
public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findById(int id);

    Optional<Member> findByEmail(String email);

    List<Member> findAll();

    void deleteById(int id);
}
