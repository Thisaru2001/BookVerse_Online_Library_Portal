package com.bookverse.repository;

import java.util.List;
import java.util.Optional;

/**
 * Operations shared by all repositories.
 *
 * @param <T> the bean type
 */
public interface CrudRepository<T> {

    Optional<T> findById(int id);

    List<T> findAll();

    /** Inserts the bean and stores the generated id in it. */
    void save(T bean);

    /** Updates the record with the bean's id; returns false if there is none. */
    boolean update(T bean);

    /** Deletes a record; returns false if there is none. */
    boolean delete(int id);
}
