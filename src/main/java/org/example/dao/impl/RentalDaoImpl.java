package org.example.dao.impl;

import org.example.config.DatabaseConfig;
import org.example.dao.RentalDao;
import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalDaoImpl implements RentalDao {

    @Override
    public Rental save(Rental entity) throws SQLException {
        String sql = "INSERT INTO rentals (user_id, book_id, returned, rental_date, due_date, returned_date) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, entity.getUser().getId());
            stmt.setInt(2, entity.getBook().getId());
            stmt.setBoolean(3, entity.isReturned());
            stmt.setDate(4, Date.valueOf(entity.getRentalDate()));
            stmt.setDate(5, Date.valueOf(entity.getDueDate()));
            stmt.setDate(6, entity.getReturnedDate() != null ? Date.valueOf(entity.getReturnedDate()) : null);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getInt("id"));
                }
            }
        }
        return entity;
    }

    @Override
    public void update(Rental entity) throws SQLException {
        String sql = "UPDATE rentals SET user_id = ?, book_id = ?, returned = ?, rental_date = ?, due_date = ?, returned_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, entity.getUser().getId());
            stmt.setInt(2, entity.getBook().getId());
            stmt.setBoolean(3, entity.isReturned());
            stmt.setDate(4, Date.valueOf(entity.getRentalDate()));
            stmt.setDate(5, Date.valueOf(entity.getDueDate()));
            stmt.setDate(6, entity.getReturnedDate() != null ? Date.valueOf(entity.getReturnedDate()) : null);
            stmt.setInt(7, entity.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM rentals WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Rental> findById(Integer id) throws SQLException {
        String sql = buildSelectWithJoins() + " WHERE r.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Rental> findAll() throws SQLException {
        List<Rental> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(buildSelectWithJoins())) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Rental> findActiveByUser(Integer userId) throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = buildSelectWithJoins() + " WHERE r.user_id = ? AND r.returned = false";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Rental> findHistoryByUser(Integer userId) throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = buildSelectWithJoins() + " WHERE r.user_id = ? ORDER BY r.rental_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean isBookCurrentlyRented(Integer bookId) throws SQLException {
        String sql = "SELECT 1 FROM rentals WHERE book_id = ? AND returned = false LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String buildSelectWithJoins() {
        return "SELECT r.*, " +
                "u.id as u_id, u.name as u_name, u.email as u_email, u.password as u_password, u.role as u_role, u.pending_fines as u_pending_fines, " +
                "b.id as b_id, b.name as b_name, b.description as b_description, b.author as b_author " +
                "FROM rentals r " +
                "JOIN users u ON u.id = r.user_id " +
                "JOIN books b ON b.id = r.book_id";
    }

    private Rental mapRow(ResultSet rs) throws SQLException {
        Users user = new Users(
                rs.getInt("u_id"),
                rs.getString("u_name"),
                rs.getString("u_email"),
                rs.getString("u_password"),
                rs.getString("u_role"),
                rs.getDouble("u_pending_fines")
        );
        Books book = new Books(
                rs.getInt("b_id"),
                rs.getString("b_name"),
                rs.getString("b_description"),
                rs.getString("b_author")
        );
        Date returnedDate = rs.getDate("returned_date");
        return new Rental(
                rs.getInt("id"),
                user,
                book,
                rs.getBoolean("returned"),
                rs.getDate("rental_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                returnedDate != null ? returnedDate.toLocalDate() : null
        );
    }
}
