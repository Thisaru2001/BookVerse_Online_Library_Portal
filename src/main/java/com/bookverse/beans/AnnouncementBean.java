package com.bookverse.beans;

import com.bookverse.model.AnnouncementCategory;
import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * A notice from the library to its visitors.
 */
public class AnnouncementBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String content;
    private String category;
    private LocalDateTime publishedAt;
    private boolean active;

    /** Creates an empty, inactive bean in category {@link AnnouncementCategory#GENERAL}. */
    public AnnouncementBean() {
        category = AnnouncementCategory.GENERAL.name();
    }

    /** Returns the database id, or 0 if the announcement is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the headline. */
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /** Returns the full text. */
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    /** Returns the name of an {@link AnnouncementCategory}. */
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    /** Returns when the announcement was published, or null if it was not yet. */
    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    /** Returns whether the announcement is shown to visitors. */
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Checks the required texts and the category.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireText("title", title);
        errors.requireText("content", content);
        errors.requireConstant("category", category, AnnouncementCategory.class);
        errors.maxLength("title", title, 200);
        errors.maxLength("content", content, 4000);
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof AnnouncementBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "AnnouncementBean{id=" + id + ", title='" + title + "', category=" + category
                + ", publishedAt=" + publishedAt + ", active=" + active + '}';
    }
}
