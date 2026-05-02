package org.example.dao;

import org.example.model.Books;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao extends CrudDao<Books, Integer> {

    Optional<Books> findByName(String name) throws SQLException;

    List<Books> findByQuery(String query) throws SQLException;
}
