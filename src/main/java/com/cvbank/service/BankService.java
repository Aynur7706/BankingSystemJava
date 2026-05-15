package com.cvbank.service;

import com.cvbank.dao.AccountDao;
import com.cvbank.dao.TransactionDao;
import com.cvbank.model.Account;
import com.cvbank.model.Transaction;
import com.cvbank.model.TransactionType;
import com.cvbank.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BankService {
    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public Account getAccountByUserId(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return accountDao.findByUserId(connection, userId)
                    .orElseThrow(() -> new IllegalStateException("Account was not found."));
        }
    }

    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Account account = accountDao.findByIdForUpdate(connection, accountId)
                        .orElseThrow(() -> new IllegalArgumentException("Account was not found."));
                BigDecimal newBalance = account.getBalance().add(amount);
                accountDao.updateBalance(connection, account.getId(), newBalance);
                transactionDao.create(connection, account.getId(), TransactionType.DEPOSIT, amount, "Cash deposit");
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Account account = accountDao.findByIdForUpdate(connection, accountId)
                        .orElseThrow(() -> new IllegalArgumentException("Account was not found."));

                if (account.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Insufficient balance.");
                }

                BigDecimal newBalance = account.getBalance().subtract(amount);
                accountDao.updateBalance(connection, account.getId(), newBalance);
                transactionDao.create(connection, account.getId(), TransactionType.WITHDRAW, amount, "Cash withdraw");
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public void transfer(int fromAccountId, String toAccountNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Account fromAccount = accountDao.findByIdForUpdate(connection, fromAccountId)
                        .orElseThrow(() -> new IllegalArgumentException("Sender account was not found."));
                Account toAccount = accountDao.findByAccountNumberForUpdate(connection, toAccountNumber)
                        .orElseThrow(() -> new IllegalArgumentException("Receiver account was not found."));

                if (fromAccount.getId() == toAccount.getId()) {
                    throw new IllegalArgumentException("You cannot transfer to your own account.");
                }

                if (fromAccount.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Insufficient balance.");
                }

                accountDao.updateBalance(connection, fromAccount.getId(), fromAccount.getBalance().subtract(amount));
                accountDao.updateBalance(connection, toAccount.getId(), toAccount.getBalance().add(amount));

                transactionDao.create(
                        connection,
                        fromAccount.getId(),
                        TransactionType.TRANSFER_OUT,
                        amount,
                        "Transfer to " + toAccount.getAccountNumber()
                );
                transactionDao.create(
                        connection,
                        toAccount.getId(),
                        TransactionType.TRANSFER_IN,
                        amount,
                        "Transfer from " + fromAccount.getAccountNumber()
                );

                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public List<Transaction> getTransactionHistory(int accountId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return transactionDao.findByAccountId(connection, accountId);
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
