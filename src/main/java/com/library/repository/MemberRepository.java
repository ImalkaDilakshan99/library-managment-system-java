
package com.library.repository;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

public interface MemberRepository {

    boolean addMember(Member member);

    boolean updateMember(Member member);

    boolean deleteMember(String memberId);

    Optional<Member> findMemberById(String memberId);

    List<Member> findAllMembers();

    List<Member> searchMembers(String keyword);
}
