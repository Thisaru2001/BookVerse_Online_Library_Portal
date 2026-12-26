package com.bookverse.service;

import com.bookverse.beans.MemberBean;
import com.bookverse.repository.MemberRepository;
import com.bookverse.util.PasswordHasher;

import java.util.Optional;

/** Checks login credentials. */
public final class AuthenticationService {

    private final MemberRepository members;
    private final PasswordHasher hasher;
    private final String unknownMemberHash;

    AuthenticationService(MemberRepository members, PasswordHasher hasher) {
        this.members = members;
        this.hasher = hasher;
        this.unknownMemberHash = hasher.hash("no member has this password");
    }

    /**
     * Returns the active member with these credentials, without the password hash. The empty
     * result deliberately does not tell whether email, password or account status was wrong.
     */
    public Optional<MemberBean> authenticate(String email, String password) {
        Optional<MemberBean> member = email == null
                ? Optional.empty() : members.findByEmail(email.strip());
        // An unknown email costs the same time, so timing does not reveal who is registered
        String hash = member.map(MemberBean::getPasswordHash).orElse(unknownMemberHash);
        boolean matches = hasher.matches(password, hash);
        return member.filter(found -> matches && found.isActive())
                .map(MemberService::withoutPasswordHash);
    }
}
