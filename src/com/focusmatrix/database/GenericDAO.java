package com.focusmatrix.database;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic DAO Interface (Rubric: Collections, Generics & OOP Interfaces)
 * Enforces standardized CRUD operations across all database entities.
 *
 * @param <T> Entity type managed by this DAO
 */
public interface GenericDAO<T> {
    boolean create(T entity) throws SQLException;
    T findById(int id) throws SQLException;
    List<T> getAll() throws SQLException;
    boolean update(T entity) throws SQLException;
    boolean delete(int id) throws SQLException;
}
