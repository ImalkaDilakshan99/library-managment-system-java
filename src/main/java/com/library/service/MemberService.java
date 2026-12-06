
package com.library.service;

import com.library.model.Member;
import com.library.repository.MemberRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * MemberService handles business logic related to library members.
 *
 * Responsibilities:
 * - Register new members
 * - Update member information
 * - Delete members
 * - Find members by ID
 * - Retrieve all members
 * - Search members
 * - Validate member information
 */
public class MemberService {

    private final MemberRepository memberRepository;

    // Constructor injection (Dependency Inversion Principle)
    public MemberService(MemberRepository memberRepository) {

        if (memberRepository == null) {
            throw new IllegalArgumentException(
                    "MemberRepository cannot be null."
            );
        }

        this.memberRepository = memberRepository;
    }

    /**
     * Register a new library member.
     */
    public void addMember(Member member) throws SQLException {

        validateMember(member);

        // Check whether member ID already exists
        Optional<Member> existingMember =
                memberRepository.findMemberById(member.getMemberId());

        if (existingMember.isPresent()) {
            throw new IllegalArgumentException(
                    "Member already exists with ID: "
                            + member.getMemberId()
            );
        }

        memberRepository.addMember(member);
    }

    /**
     * Update existing member information.
     */
    public boolean updateMember(Member member) throws SQLException {

        validateMember(member);

        Optional<Member> existingMember =
                memberRepository.findMemberById(member.getMemberId());

        if (existingMember.isEmpty()) {
            throw new IllegalArgumentException(
                    "Member not found with ID: "
                            + member.getMemberId()
            );
        }

        return memberRepository.updateMember(member);
    }

    /**
     * Delete a member using member ID.
     */
    public boolean deleteMember(String memberId) throws SQLException {

        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Member ID cannot be empty."
            );
        }

        Optional<Member> existingMember =
                memberRepository.findMemberById(memberId);

        if (existingMember.isEmpty()) {
            throw new IllegalArgumentException(
                    "Member not found with ID: " + memberId
            );
        }

        return memberRepository.deleteMember(memberId);
    }

    /**
     * Find a member using member ID.
     */
    public Optional<Member> getMemberById(String memberId)
            throws SQLException {

        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Member ID cannot be empty."
            );
        }

        return memberRepository.findMemberById(memberId);
    }

    /**
     * Retrieve all registered members.
     */
    public List<Member> getAllMembers() throws SQLException {

        return memberRepository.findAllMembers();
    }

    /**
     * Search members using a keyword.
     */
    public List<Member> searchMembers(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return memberRepository.findAllMembers();
        }

        return memberRepository.searchMembers(keyword.trim());
    }

    /**
     * Validate member information.
     */
    private void validateMember(Member member) {

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member cannot be null."
            );
        }

        if (member.getMemberId() == null ||
                member.getMemberId().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Member ID is required."
            );
        }

        if (member.getName() == null ||
                member.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Member name is required."
            );
        }
    }
}
