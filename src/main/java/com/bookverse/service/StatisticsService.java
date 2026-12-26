package com.bookverse.service;

import com.bookverse.beans.Activity;
import com.bookverse.beans.LibraryStatistics;
import com.bookverse.beans.MemberBean;
import com.bookverse.repository.StatisticsRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Figures for the home page and the administration dashboard. */
public final class StatisticsService {

    private static final int RECENT_ACTIVITIES = 8;

    private final StatisticsRepository statistics;
    private final AccessControl access;
    private final Clock clock;

    StatisticsService(StatisticsRepository statistics, AccessControl access, Clock clock) {
        this.statistics = statistics;
        this.access = access;
        this.clock = clock;
    }

    /** Returns totals only, which reveal nothing about individual members. */
    public LibraryStatistics getStatistics() {
        return statistics.getStatistics(LocalDate.now(clock));
    }

    public List<Activity> getRecentActivities(MemberBean actor) {
        access.requireAdmin(actor);
        return statistics.findRecentActivities(RECENT_ACTIVITIES);
    }
}
