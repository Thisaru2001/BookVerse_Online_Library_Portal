package com.bookverse.beans;

import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.util.Map;

/**
 * A subject area that groups books, such as "Science".
 *
 * <p>Book categories are data managed by the library, which is why they are not an enum.
 */
public class CategoryBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String description;

    /** Creates an empty bean, as required by the JavaBeans conventions. */
    public CategoryBean() {
        // All properties keep their Java default values
    }

    /** Returns the database id, or 0 if the category is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the name. */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /** Returns the description, if any. */
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Checks the required name.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireText("name", name);
        errors.maxLength("name", name, 50);
        errors.maxLength("description", description, 255);
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof CategoryBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "CategoryBean{id=" + id + ", name='" + name + "'}";
    }
}
