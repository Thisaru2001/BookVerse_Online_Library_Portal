package com.bookverse.beans;

import java.io.Serializable;
import java.util.ArrayList;

/** One page of a list of books, with what is needed to link to the other pages. */
public class BookPage implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<BookBean> books;
    private int page;
    private int totalPages;
    private int totalBooks;

    public BookPage() {
        // Required by the JavaBeans specification
    }

    public ArrayList<BookBean> getBooks() {
        return books;
    }

    public void setBooks(ArrayList<BookBean> books) {
        this.books = books;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(int totalBooks) {
        this.totalBooks = totalBooks;
    }
}
