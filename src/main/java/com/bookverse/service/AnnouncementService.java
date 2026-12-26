package com.bookverse.service;

import com.bookverse.beans.AnnouncementBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.NotFoundException;
import com.bookverse.exception.ValidationException;
import com.bookverse.repository.AnnouncementRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/** Announcements: active ones are public, all are managed by administrators. */
public final class AnnouncementService {

    private final AnnouncementRepository announcements;
    private final AccessControl access;
    private final Clock clock;

    AnnouncementService(AnnouncementRepository announcements, AccessControl access, Clock clock) {
        this.announcements = announcements;
        this.access = access;
        this.clock = clock;
    }

    public List<AnnouncementBean> getActiveAnnouncements() {
        return announcements.findActive();
    }

    public List<AnnouncementBean> getAllAnnouncements(MemberBean actor) {
        access.requireAdmin(actor);
        return announcements.findAll();
    }

    public AnnouncementBean getAnnouncement(MemberBean actor, int id) {
        access.requireAdmin(actor);
        return find(id);
    }

    public AnnouncementBean addAnnouncement(MemberBean actor, AnnouncementBean announcement) {
        access.requireAdmin(actor);
        validate(announcement);
        announcement.setPublishedAt(announcement.isActive() ? now() : null);
        announcements.save(announcement);
        return announcement;
    }

    /** Changes an announcement; it keeps the time at which it was first published. */
    public AnnouncementBean updateAnnouncement(MemberBean actor, AnnouncementBean announcement) {
        access.requireAdmin(actor);
        validate(announcement);
        LocalDateTime published = find(announcement.getId()).getPublishedAt();
        announcement.setPublishedAt(
                published == null && announcement.isActive() ? now() : published);
        announcements.update(announcement);
        return announcement;
    }

    public void deleteAnnouncement(MemberBean actor, int id) {
        access.requireAdmin(actor);
        if (!announcements.delete(id)) {
            throw notFound();
        }
    }

    private AnnouncementBean find(int id) {
        return announcements.findById(id).orElseThrow(AnnouncementService::notFound);
    }

    private static void validate(AnnouncementBean announcement) {
        Map<String, String> errors = announcement.validate();
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Announcement not found");
    }
}
