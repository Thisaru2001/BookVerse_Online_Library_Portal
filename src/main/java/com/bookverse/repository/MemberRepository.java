package com.bookverse.repository;

import com.bookverse.beans.MemberBean;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Stores members. {@link #update} leaves the password alone, so that a bean without its
 * hash can be saved safely; {@link #updatePasswordHash} is the only way to change it.
 */
public interface MemberRepository extends CrudRepository<MemberBean> {

    /** Finds a member by email address, ignoring case. */
    Optional<MemberBean> findByEmail(String email);

    List<MemberBean> findByIds(Collection<Integer> ids);

    /** Returns the most recently created accounts, latest first. */
    List<MemberBean> findNewest(int limit);

    boolean updatePasswordHash(int id, String passwordHash);
}
