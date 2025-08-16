import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class ATM {

    private static final String url = "jdbc:mysql://localhost:3306/ATM_db";
    private static final String user = "root";
    private static final String password = "GS1234";
    private static Connection connection;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Welcome to ATM");
            String loggedInCardNumber = login(connection, scanner);
            while (loggedInCardNumber != null) {
                System.out.println("Choose what to do: \n 1- Withdraw Money \n 2- Deposit \n 3- Transfer \n 4- Transaction History \n 5- Quit");
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                switch (choice) {
                    case 1:
                        withdraw(connection, scanner, loggedInCardNumber);
                        break;
                    case 2:
                        deposit(connection, scanner, loggedInCardNumber);
                        break;
                    case 3:
                        transfer(connection, scanner, loggedInCardNumber);
                        break;
                    case 4:
                        transactionHistory(connection, loggedInCardNumber);
                        break;
                    case 5:
                        System.out.println("Thank you! Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("ATM can't be used right now: " + e.getMessage());
        }
    }

    public static String login(Connection connection, Scanner scanner) {
        System.out.print("Enter your 16 digit card number: ");
        String cardNumber = scanner.nextLine();
        int trials = 5;
        while (cardNumber.length() != 16 && trials > 0) {
            System.out.println("Enter a valid card number");
            cardNumber = scanner.nextLine();
            trials--;
        }
        if (cardNumber.length() != 16) {
            System.out.println("Too many attempts. Exiting.....");
            return null;
        }
        if (userExists(connection, cardNumber)) {
            System.out.println("User found");
            System.out.print("Enter your pin: ");
            String pin = scanner.nextLine();
            trials = 5;
            while (!validatePin(connection, cardNumber, pin) && trials > 1) {
                System.out.print("Enter correct pin: ");
                pin = scanner.nextLine();
                trials--;
            }
            if (!validatePin(connection, cardNumber, pin)) {
                System.out.println("Too many attempts. Exiting.....");
                return null;
            }
            System.out.println("Login successful");
            return cardNumber;
        }
        return null;
    }

    public static boolean validatePin(Connection conn, String card_number, String pin) {
        String query = "SELECT * FROM user_cards WHERE card_number = ? AND pin = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, card_number);
            pstmt.setString(2, pin);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Entered pin is incorrect!");
            return false;
        }
    }

    public static boolean userExists(Connection connection, String cardNumber) {
        String query = "SELECT * FROM user_cards WHERE card_number = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, cardNumber);
            ResultSet set = preparedStatement.executeQuery();
            return set.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String getAccountNumber(Connection connection, String cardNumber) throws SQLException {
        String getAccountQuery = "SELECT account_number FROM user_cards WHERE card_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(getAccountQuery)) {
            stmt.setString(1, cardNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("account_number");
        }
        return null;
    }

    public static void withdraw(Connection connection, Scanner scanner, String cardNumber) {
        try {
            String accountNumber = getAccountNumber(connection, cardNumber);
            if (accountNumber == null) {
                System.out.println("Account not found.");
                return;
            }

            System.out.print("Enter amount to withdraw: ");
            BigDecimal amount = scanner.nextBigDecimal();
            scanner.nextLine();

            String getBalanceQuery = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement balanceStmt = connection.prepareStatement(getBalanceQuery);
            balanceStmt.setString(1, accountNumber);
            ResultSet balanceResult = balanceStmt.executeQuery();
            if (!balanceResult.next()) {
                System.out.println("Balance retrieval failed.");
                return;
            }
            BigDecimal currentBalance = balanceResult.getBigDecimal("balance");

            if (amount.compareTo(currentBalance) > 0) {
                System.out.println("Insufficient balance.");
                return;
            }

            String updateQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
            updateStmt.setBigDecimal(1, amount);
            updateStmt.setString(2, accountNumber);
            updateStmt.executeUpdate();

            logTransaction(connection, accountNumber, "withdraw", amount);
            System.out.println("Withdrawal of Rs." + amount + " successful.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error during withdrawal: " + e.getMessage());
        }
    }

    public static void deposit(Connection connection, Scanner scanner, String cardNumber) {
        try {
            String accountNumber = getAccountNumber(connection, cardNumber);
            if (accountNumber == null) {
                System.out.println("Account not found.");
                return;
            }

            System.out.print("Enter amount to deposit: ");
            BigDecimal amount = scanner.nextBigDecimal();
            scanner.nextLine();

            String updateQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
            updateStmt.setBigDecimal(1, amount);
            updateStmt.setString(2, accountNumber);
            updateStmt.executeUpdate();

            logTransaction(connection, accountNumber, "deposit", amount);
            System.out.println("Deposit of Rs." + amount + " successful.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error during deposit: " + e.getMessage());
        }
    }

    public static void transfer(Connection connection, Scanner scanner, String cardNumber) {
        try {
            String fromAccount = getAccountNumber(connection, cardNumber);
            if (fromAccount == null) {
                System.out.println("Sender account not found.");
                return;
            }

            System.out.print("Enter recipient's account number: ");
            String toAccount = scanner.nextLine();

            System.out.print("Enter amount to transfer: ");
            BigDecimal amount = scanner.nextBigDecimal();
            scanner.nextLine();

            String balanceQuery = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement balStmt = connection.prepareStatement(balanceQuery);
            balStmt.setString(1, fromAccount);
            ResultSet rs = balStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Sender balance not found.");
                return;
            }
            BigDecimal senderBalance = rs.getBigDecimal("balance");
            if (amount.compareTo(senderBalance) > 0) {
                System.out.println("Insufficient funds.");
                return;
            }

            connection.setAutoCommit(false);

            String debit = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
            PreparedStatement debitStmt = connection.prepareStatement(debit);
            debitStmt.setBigDecimal(1, amount);
            debitStmt.setString(2, fromAccount);
            debitStmt.executeUpdate();

            String credit = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement creditStmt = connection.prepareStatement(credit);
            creditStmt.setBigDecimal(1, amount);
            creditStmt.setString(2, toAccount);
            creditStmt.executeUpdate();

            logTransaction(connection, fromAccount, "transfer-out", amount);
            logTransaction(connection, toAccount, "transfer-in", amount);

            connection.commit();
            System.out.println("Transfer of Rs." + amount + " successful.");
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            System.out.println("Transfer failed: " + e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void transactionHistory(Connection connection, String cardNumber) {
        try {
            String accountNumber = getAccountNumber(connection, cardNumber);
            if (accountNumber == null) {
                System.out.println("Account not found.");
                return;
            }

            String historyQuery = "SELECT * FROM transactions WHERE account_number = ? ORDER BY timestamp DESC";
            PreparedStatement stmt = connection.prepareStatement(historyQuery);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nTransaction History:");
            while (rs.next()) {
                System.out.println(rs.getTimestamp("timestamp") + " | " + rs.getString("type") + " | Rs. " + rs.getBigDecimal("amount"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error fetching transaction history: " + e.getMessage());
        }
    }

    public static void logTransaction(Connection connection, String accountNumber, String type, BigDecimal amount) throws SQLException {
        String txnLog = "INSERT INTO transactions (account_number, type, amount) VALUES (?, ?, ?)";
        PreparedStatement logStmt = connection.prepareStatement(txnLog);
        logStmt.setString(1, accountNumber);
        logStmt.setString(2, type);
        logStmt.setBigDecimal(3, amount);
        logStmt.executeUpdate();
    }
}
