package com.bookverse.beans;

import com.bookverse.util.ValidationErrors;

import java.io.Serializable;
import java.time.Year;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * A book title held by the library, with its copy counts.
 */
public class BookBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Oldest plausible year, which mainly catches typing errors. */
    private static final int MIN_PUBLICATION_YEAR = 1000;
    private static final int MAX_COPIES = 1000;
    private static final Pattern ISBN = Pattern.compile("\\d{9}[\\dXx]|\\d{13}");
    private static final Pattern COVER_IMAGE = Pattern.compile("(https:/)?/[^/\\\\\\s]\\S*");

    private int id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String description;
    private String category;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private String coverImage;
    private boolean available;

    /** Creates an empty bean, as required by the JavaBeans conventions. */
    public BookBean() {
        // All properties keep their Java default values
    }

    /** Returns the database id, or 0 if the book is not saved yet. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns the ISBN-10 or ISBN-13, with or without hyphens. */
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    /** Returns the title. */
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /** Returns the author or authors. */
    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    /** Returns the publisher, if known. */
    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    /** Returns the description, if any. */
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /** Returns the name of the category (see {@link CategoryBean}). */
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    /** Returns the year of publication. */
    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    /** Returns the number of copies the library owns. */
    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    /** Returns the number of copies that are neither on loan nor held for a reservation. */
    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    /** Returns the https address or application path of the cover image, if any. */
    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    /** Returns whether at least one copy can be borrowed. */
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Checks the required fields and the consistency of the copy counts.
     *
     * @return messages by property name; empty if the bean is valid
     */
    public Map<String, String> validate() {
        ValidationErrors errors = new ValidationErrors();
        errors.requireText("isbn", isbn);
        errors.check("isbn", isbn == null || ISBN.matcher(isbn.replace("-", "")).matches(),
                "must be a 10 or 13 digit ISBN");
        errors.requireText("title", title);
        errors.requireText("author", author);
        errors.requireText("category", category);
        // Next year is accepted, because books are announced before publication
        int maxYear = Year.now().getValue() + 1;
        errors.check("publicationYear",
                publicationYear >= MIN_PUBLICATION_YEAR && publicationYear <= maxYear,
                "must be between " + MIN_PUBLICATION_YEAR + " and " + maxYear);
        errors.check("totalCopies", totalCopies >= 0, "must not be negative");
        errors.check("totalCopies", totalCopies <= MAX_COPIES,
                "must not be more than " + MAX_COPIES);
        errors.check("availableCopies", availableCopies >= 0 && availableCopies <= totalCopies,
                "must be between 0 and the total number of copies");
        errors.check("available", !available || availableCopies > 0,
                "requires at least one available copy");
        errors.check("coverImage", coverImage == null || COVER_IMAGE.matcher(coverImage).matches(),
                "must start with https:// or with / for a file of this application");
        errors.maxLength("title", title, 200);
        errors.maxLength("author", author, 200);
        errors.maxLength("publisher", publisher, 100);
        errors.maxLength("description", description, 2000);
        errors.maxLength("coverImage", coverImage, 255);
        return errors.asMap();
    }

    /** Saved records are equal when their ids match; an unsaved one equals only itself. */
    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof BookBean that && id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "BookBean{id=" + id + ", isbn='" + isbn + "', title='" + title
                + "', author='" + author + "', category='" + category
                + "', availableCopies=" + availableCopies + "/" + totalCopies
                + ", available=" + available + '}';
    }
}
