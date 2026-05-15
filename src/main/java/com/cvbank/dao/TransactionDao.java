package com.cvbank.dao;

import com.cvbank.model.Transaction;
import com.cvbank.model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {
    public void create(Connection connection, int accountId, TransactionType type, java.math.BigDecimal amount,
                       String description) throws SQLException {
        String sql = """
                INSERT INTO transactions (account_id, type, amount, description)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);
            statement.setString(2, type.name());
            statement.setBigDecimal(3, amount);
            statement.setString(4, description);
            statement.executeUpdate();
        }
    }

    public List<Transaction> findByAccountId(Connection connection, int accountId) throws SQLException {
        String sql = """
                SELECT id, account_id, type, amount, description, created_at
                FROM transactions
                WHERE account_id = ?
                ORDER BY created_at DESC, id DESC
                """;

        List<Transaction> transactions = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(mapTransaction(resultSet));
                }
            }
        }

        return transactions;
    }

    private Transaction mapTransaction(ResultSet resultSet) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(resultSet.getInt("id"));
        transaction.setAccountId(resultSet.getInt("account_id"));
        transaction.setType(TransactionType.valueOf(resultSet.getString("type")));
        transaction.setAmount(resultSet.getBigDecimal("amount"));
        transaction.setDescription(resultSet.getString("description"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            transaction.setCreatedAt(createdAt.toLocalDateTime());
        }
        return transaction;
    }
}
