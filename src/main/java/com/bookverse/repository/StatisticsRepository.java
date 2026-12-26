package com.bookverse.repository;

import com.bookverse.beans.Activity;
import com.bookverse.beans.LibraryStatistics;

import java.time.LocalDate;
import java.util.List;

/** Reads figures and events across all tables. */
public interface StatisticsRepository {

    /** Counts everything; loans due before the given day are overdue. */
    LibraryStatistics getStatistics(LocalDate today);

    /** Returns the latest registrations, reservations, loans and returns, newest first. */
    List<Activity> findRecentActivities(int limit);
}
