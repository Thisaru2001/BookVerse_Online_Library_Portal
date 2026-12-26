package com.bookverse.service;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.BusinessRuleException;
import com.bookverse.exception.DuplicateKeyException;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import com.bookverse.model.UserRole;
import com.bookverse.repository.MemberRepository;
import com.bookverse.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Registration and member accounts. Returned beans never contain the password hash. */
public final class MemberService {

    private static final Logger LOG = LoggerFactory.getLogger(MemberService.class);
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final MemberRepository members;
    private final PasswordHasher hasher;
    private final AccessControl access;

    MemberService(MemberRepository members, PasswordHasher hasher, AccessControl access) {
        this.members = members;
        this.hasher = hasher;
        this.access = access;
    }

    /**
     * Creates an active account. The role is always MEMBER, whatever the details contain, so
     * that nobody can register as an administrator.
     */
    public MemberBean register(MemberBean details, String password) {
        MemberBean member = new MemberBean();
        copyProfile(details, member);
        member.setEmail(details.getEmail() == null ? null : details.getEmail().strip());
        member.setRole(UserRole.MEMBER.name());
        member.setActive(true);

        Map<String, String> errors = new LinkedHashMap<>(member.validate());
        errors.remove("passwordHash"); // Created below, after the password itself was checked
        checkPassword(password, errors);
        throwIfInvalid(errors);
        if (members.findByEmail(member.getEmail()).isPresent()) {
            throw emailTaken();
        }

        member.setPasswordHash(hasher.hash(password));
        try {
            members.save(member);
        } catch (DuplicateKeyException e) {
            // Another registration with this email came first, after the check above
            throw emailTaken();
        }
        LOG.info("Member {} registered", member.getId());
        return withoutPasswordHash(find(member.getId()));
    }

    public MemberBean getMember(MemberBean actor, int memberId) {
        access.requireSelfOrAdmin(actor, memberId);
        return withoutPasswordHash(find(memberId));
    }

    public List<MemberBean> getAllMembers(MemberBean actor) {
        access.requireAdmin(actor);
        return members.findAll().stream().map(MemberService::withoutPasswordHash).toList();
    }

    /** Returns the most recently created accounts, latest first. */
    public List<MemberBean> getNewestMembers(MemberBean actor, int limit) {
        access.requireAdmin(actor);
        return members.findNewest(limit).stream()
                .map(MemberService::withoutPasswordHash).toList();
    }

    /** Returns the members with these ids by id, to show names next to loans or reservations. */
    public Map<Integer, MemberBean> getMembersById(MemberBean actor, Collection<Integer> ids) {
        access.requireAdmin(actor);
        return members.findByIds(Set.copyOf(ids)).stream()
                .map(MemberService::withoutPasswordHash)
                .collect(Collectors.toMap(MemberBean::getId, Function.identity()));
    }

    /** Changes name, phone and address of the member with the id of the given bean. */
    public MemberBean updateProfile(MemberBean actor, MemberBean changes) {
        access.requireSelfOrAdmin(actor, changes.getId());
        MemberBean member = find(changes.getId());
        copyProfile(changes, member);
        throwIfInvalid(member.validate());
        members.update(member);
        return withoutPasswordHash(member);
    }

    /** Lets members change their own password, after confirming the current one. */
    public void changePassword(MemberBean actor, String currentPassword, String newPassword) {
        MemberBean member = access.requireActive(actor);
        if (!hasher.matches(currentPassword, member.getPasswordHash())) {
            throw new ValidationException(Map.of("currentPassword", "is not correct"));
        }
        Map<String, String> errors = new LinkedHashMap<>();
        checkPassword(newPassword, errors);
        throwIfInvalid(errors);
        members.updatePasswordHash(member.getId(), hasher.hash(newPassword));
        LOG.info("Member {} changed their password", member.getId());
    }

    /** Blocks or unblocks an account. Accounts are not deleted, which keeps the loan history. */
    public void setActive(MemberBean actor, int memberId, boolean active) {
        access.requireAdmin(actor);
        if (actor.getId() == memberId && !active) {
            throw new BusinessRuleException("You cannot deactivate your own account");
        }
        MemberBean member = find(memberId);
        member.setActive(active);
        members.update(member);
        LOG.info("Member {} set active={} by {}", memberId, active, actor.getId());
    }

    /** Removes the hash from a bean that is about to leave the service layer. */
    static MemberBean withoutPasswordHash(MemberBean member) {
        member.setPasswordHash(null);
        return member;
    }

    private MemberBean find(int id) {
        return members.findById(id)
                .orElseThrow(() -> new NotFoundException("Member not found"));
    }

    private static void copyProfile(MemberBean from, MemberBean to) {
        to.setFullName(from.getFullName());
        to.setPhone(from.getPhone());
        to.setAddress(from.getAddress());
    }

    private static void checkPassword(String password, Map<String, String> errors) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            errors.put("password", "must have at least " + MIN_PASSWORD_LENGTH + " characters");
        } else if (!PasswordHasher.fits(password)) {
            errors.put("password", "is too long");
        }
    }

    private static void throwIfInvalid(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static BusinessRuleException emailTaken() {
        return new BusinessRuleException("This email address is already registered");
    }
}
