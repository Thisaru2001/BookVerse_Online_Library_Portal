package com.bookverse.service;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.AccessDeniedException;
import com.bookverse.model.UserRole;
import com.bookverse.repository.MemberRepository;

/**
 * Decides who may do what. The acting member is read from the database again on every check,
 * because the copy in a session may be older than a change of role or a deactivation.
 */
final class AccessControl {

    private final MemberRepository members;

    AccessControl(MemberRepository members) {
        this.members = members;
    }

    /** Requires a logged-in member whose account is still active. */
    MemberBean requireActive(MemberBean actor) {
        if (actor == null) {
            throw new AccessDeniedException("Please log in first");
        }
        return members.findById(actor.getId())
                .filter(MemberBean::isActive)
                .orElseThrow(() -> new AccessDeniedException("This account is not active"));
    }

    void requireAdmin(MemberBean actor) {
        if (!isAdmin(requireActive(actor))) {
            throw new AccessDeniedException("Only administrators may do this");
        }
    }

    /** Requires the member role: administrators manage the library but do not use it as members. */
    MemberBean requireMember(MemberBean actor) {
        MemberBean current = requireActive(actor);
        if (isAdmin(current)) {
            throw new AccessDeniedException("Only members may do this");
        }
        return current;
    }

    /** Requires that members act for themselves; administrators may act for anyone. */
    void requireSelfOrAdmin(MemberBean actor, int memberId) {
        MemberBean current = requireActive(actor);
        if (current.getId() != memberId && !isAdmin(current)) {
            throw new AccessDeniedException("Members may only access their own records");
        }
    }

    private static boolean isAdmin(MemberBean member) {
        return UserRole.ADMIN.name().equals(member.getRole());
    }
}
