package com.bookverse.repository;

import com.bookverse.beans.ReservationBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Stores reservations. "Active" means pending or approved. */
public interface ReservationRepository extends CrudRepository<ReservationBean> {

    /** Returns the member's reservations, newest first. */
    List<ReservationBean> findReservationsByMember(int memberId);

    Optional<ReservationBean> findActive(int memberId, int bookId);

    boolean hasActiveForBook(int bookId);

    /** Finds approved reservations whose collection deadline has passed. */
    List<ReservationBean> findLapsed(LocalDateTime now);

    int deleteByBook(int bookId);
}
