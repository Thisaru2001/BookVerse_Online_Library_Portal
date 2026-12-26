/**
 * Repositories: domain-oriented access to the beans, used by the service layer.
 *
 * <p>The interfaces speak in beans. The implementations in {@code repository.jdbc} contain
 * the SQL and run it through {@code com.bookverse.dao}. They hold no business rules.
 */
package com.bookverse.repository;
