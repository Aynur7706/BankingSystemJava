package com.cvbank.service;

import com.cvbank.dao.AccountDao;
import com.cvbank.dao.UserDao;
import com.cvbank.model.User;
import com.cvbank.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class AuthService {
    private final UserDao userDao = new UserDao();
    private final AccountDao accountDao = new AccountDao();

    public User register(String fullName, String username, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                if (userDao.existsByUsername(connection, username)) {
                    throw new IllegalArgumentException("Username already exists.");
                }

                User user = new User(fullName, username, password);
                int userId = userDao.create(connection, user);
                accountDao.create(connection, userId, generateAccountNumber());
                connection.commit();
                user.setId(userId);
                return user;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public Optional<User> login(String username, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return userDao.findByUsernameAndPassword(connection, username, password);
        }
    }

    private String generateAccountNumber() {
        long number = ThreadLocalRandom.current().nextLong(100_000_0000L, 999_999_9999L);
        return "AZ" + number;
    }
}
