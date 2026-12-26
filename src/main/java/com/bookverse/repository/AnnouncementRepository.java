package com.bookverse.repository;

import com.bookverse.beans.AnnouncementBean;

import java.util.List;

/** Stores announcements. */
public interface AnnouncementRepository extends CrudRepository<AnnouncementBean> {

    /** Returns the announcements shown to visitors, newest first. */
    List<AnnouncementBean> findActive();
}
