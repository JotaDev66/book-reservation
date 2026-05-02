package org.example.dao;

import org.example.model.Rental;
import org.example.model.Users;
import org.example.model.Books;

import java.sql.SQLException;
import java.util.List;

public interface RentalDao extends CrudDao<Rental, Integer> {

    List<Rental> findActiveByUser(Integer userId) throws SQLException;

    List<Rental> findHistoryByUser(Integer userId) throws SQLException;

    boolean isBookCurrentlyRented(Integer bookId) throws SQLException;
}
