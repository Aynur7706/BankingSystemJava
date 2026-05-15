package com.cvbank.dao;

import com.cvbank.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class AccountDao {
    public void create(Connection connection, int userId, String accountNumber) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_number, balance) VALUES (?, ?, 0.00)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, accountNumber);
            statement.executeUpdate();
        }
    }

    public Optional<Account> findByUserId(Connection connection, int userId) throws SQLException {
        String sql = "SELECT id, user_id, account_number, balance, created_at FROM accounts WHERE user_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapAccount(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Account> findByAccountNumberForUpdate(Connection connection, String accountNumber) throws SQLException {
        String sql = """
                SELECT id, user_id, account_number, balance, created_at
                FROM accounts
                WHERE account_number = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapAccount(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Account> findByIdForUpdate(Connection connection, int accountId) throws SQLException {
        String sql = """
                SELECT id, user_id, account_number, balance, created_at
                FROM accounts
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapAccount(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public void updateBalance(Connection connection, int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, accountId);
            statement.executeUpdate();
        }
    }

    private Account mapAccount(ResultSet resultSet) throws SQLException {
        Account account = new Account();
        account.setId(resultSet.getInt("id"));
        account.setUserId(resultSet.getInt("user_id"));
        account.setAccountNumber(resultSet.getString("account_number"));
        account.setBalance(resultSet.getBigDecimal("balance"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            account.setCreatedAt(createdAt.toLocalDateTime());
        }
        return account;
    }
}
