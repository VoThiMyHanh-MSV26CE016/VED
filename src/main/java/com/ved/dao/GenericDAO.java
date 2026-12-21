package com.ved.dao;

import java.sql.SQLException;

/**
 * Basic operations every DAO must provide.
 * T is the type of object the DAO works with (for example Word).
 */
public interface GenericDAO<T> {

    /** Adds a new item. Returns true if it was saved. */
    boolean insert(T item) throws SQLException;

    /** Saves changes to an existing item. Returns true if a row was changed. */
    boolean update(T item) throws SQLException;

    /** Deletes the item with this id. Returns true if a row was deleted. */
    boolean delete(int id) throws SQLException;

    /** Finds one item by id. Returns null if not found. */
    T findById(int id) throws SQLException;
}
