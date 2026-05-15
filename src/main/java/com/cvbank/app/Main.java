package com.cvbank.app;

import com.cvbank.model.Account;
import com.cvbank.model.Transaction;
import com.cvbank.model.User;
import com.cvbank.service.AuthService;
import com.cvbank.service.BankService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService = new AuthService();
    private final BankService bankService = new BankService();

    public static void main(String[] args) {
        new Main().start();
    }

    private void start() {
        while (true) {
            System.out.println("\n=== Banking System Java ===");
            System.out.println("1. Create account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> register();
                    case "2" -> login();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException exception) {
                System.out.println("Database error: " + exception.getMessage());
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void register() throws SQLException {
        System.out.print("Full name: ");
        String fullName = scanner.nextLine();
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.register(fullName, username, password);
        Account account = bankService.getAccountByUserId(user.getId());

        System.out.println("Account created successfully.");
        System.out.println("Your account number: " + account.getAccountNumber());
    }

    private void login() throws SQLException {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        Optional<User> optionalUser = authService.login(username, password);
        if (optionalUser.isEmpty()) {
            System.out.println("Invalid username or password.");
            return;
        }

        User user = optionalUser.get();
        System.out.println("Welcome, " + user.getFullName() + "!");
        accountMenu(user);
    }

    private void accountMenu(User user) throws SQLException {
        while (true) {
            Account account = bankService.getAccountByUserId(user.getId());

            System.out.println("\n=== Account Menu ===");
            System.out.println("Account number: " + account.getAccountNumber());
            System.out.println("Balance: " + account.getBalance() + " AZN");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Transaction history");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> deposit(account.getId());
                case "2" -> withdraw(account.getId());
                case "3" -> transfer(account.getId());
                case "4" -> showTransactionHistory(account.getId());
                case "0" -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void deposit(int accountId) throws SQLException {
        BigDecimal amount = readAmount("Deposit amount: ");
        bankService.deposit(accountId, amount);
        System.out.println("Deposit completed.");
    }

    private void withdraw(int accountId) throws SQLException {
        BigDecimal amount = readAmount("Withdraw amount: ");
        bankService.withdraw(accountId, amount);
        System.out.println("Withdraw completed.");
    }

    private void transfer(int accountId) throws SQLException {
        System.out.print("Receiver account number: ");
        String receiverAccountNumber = scanner.nextLine();
        BigDecimal amount = readAmount("Transfer amount: ");
        bankService.transfer(accountId, receiverAccountNumber, amount);
        System.out.println("Transfer completed.");
    }

    private void showTransactionHistory(int accountId) throws SQLException {
        List<Transaction> transactions = bankService.getTransactionHistory(accountId);

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n--- Transaction History ---");
        for (Transaction transaction : transactions) {
            System.out.printf(
                    "%s | %-12s | %10.2f AZN | %s%n",
                    transaction.getCreatedAt(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getDescription()
            );
        }
    }

    private BigDecimal readAmount(String label) {
        System.out.print(label);
        try {
            return new BigDecimal(scanner.nextLine());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid amount format.");
        }
    }
}
