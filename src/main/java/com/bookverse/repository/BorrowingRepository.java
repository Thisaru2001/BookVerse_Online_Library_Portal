package com.bookverse.repository;

import com.bookverse.beans.BorrowingBean;

import java.time.LocalDate;
import java.util.List;

/** Stores loans. "Active" means not returned. */
public interface BorrowingRepository extends CrudRepository<BorrowingBean> {

    /** Returns the member's loans, newest first. */
    List<BorrowingBean> findBorrowingsByMember(int memberId);

    /** Finds active loans that were due before the given day, longest overdue first. */
    List<BorrowingBean> findOverdue(LocalDate today);

    /** Stores the overdue status for active loans due before the given day. */
    int markOverdue(LocalDate today);

    boolean hasActiveForBook(int bookId);

    int deleteByBook(int bookId);
}
