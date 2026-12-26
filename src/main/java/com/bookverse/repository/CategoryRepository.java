package com.bookverse.repository;

import com.bookverse.beans.CategoryBean;

import java.util.Map;
import java.util.Optional;

/** Stores book categories. */
public interface CategoryRepository extends CrudRepository<CategoryBean> {

    Optional<CategoryBean> findByName(String name);

    boolean hasBooks(int id);

    /** Returns the number of books by category id; empty categories are left out. */
    Map<Integer, Integer> countBooks();
}
