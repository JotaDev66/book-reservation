package org.example.dao;

import org.example.model.Users;

import java.sql.SQLException;
import java.util.Optional;

public interface UserDao extends CrudDao<Users, Integer> {

    Optional<Users> findByEmail(String email) throws SQLException;

    Optional<Users> findByEmailAndPassword(String email, String password) throws SQLException;
}
