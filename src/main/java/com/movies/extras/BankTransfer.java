package com.movies.extras;

import java.math.BigDecimal;
import java.sql.*;

public class BankTransfer {

    private static final String URL = "jdbc:h2:mem:bank;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASS = "";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            createSchema(conn);
            seedAccounts(conn);

            System.out.println("=== Начальное состояние ===");
            printAccounts(conn);

            System.out.println("\n=== Корректный перевод: 200 со счёта 1 на счёт 2 ===");
            transfer(conn, 1, 2, 200);
            printAccounts(conn);

            System.out.println("\n=== Перевод при недостатке средств: 10000 со счёта 3 на счёт 1 ===");
            transfer(conn, 3, 1, 10000);
            printAccounts(conn);

            System.out.println("\n=== Перевод на несуществующий счёт 999 (ошибка) ===");
            transfer(conn, 1, 999, 50);
            printAccounts(conn);
        }
    }

    static void createSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS accounts");
            stmt.execute("""
                CREATE TABLE accounts (
                    id      INT PRIMARY KEY,
                    owner   VARCHAR(100) NOT NULL,
                    balance DECIMAL(10,2) NOT NULL
                )
            """);
        }
    }

    static void seedAccounts(Connection conn) throws SQLException {
        String sql = "INSERT INTO accounts (id, owner, balance) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Object[][] rows = {
                    {1, "Алиса", new BigDecimal("1000.00")},
                    {2, "Борис", new BigDecimal("500.00")},
                    {3, "Виктор", new BigDecimal("250.00")},
            };
            for (Object[] row : rows) {
                pstmt.setInt(1, (Integer) row[0]);
                pstmt.setString(2, (String) row[1]);
                pstmt.setBigDecimal(3, (BigDecimal) row[2]);
                pstmt.executeUpdate();
            }
        }
    }

    static void printAccounts(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, owner, balance FROM accounts ORDER BY id")) {
            while (rs.next()) {
                System.out.printf("  id=%d | %-10s | %s%n",
                        rs.getInt("id"), rs.getString("owner"), rs.getBigDecimal("balance"));
            }
        }
    }

    /**
     * Перевод средств между счетами с управлением транзакцией.
     * При недостатке средств или ошибке — выполняется rollback.
     */
    static void transfer(Connection conn, int fromId, int toId, double amount) {
        BigDecimal sum = BigDecimal.valueOf(amount);
        try {
            conn.setAutoCommit(false);

            // 1. Проверить, что счёт-источник существует и на нём достаточно средств
            BigDecimal fromBalance = null;
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT balance FROM accounts WHERE id = ? FOR UPDATE")) {
                pstmt.setInt(1, fromId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        fromBalance = rs.getBigDecimal("balance");
                    }
                }
            }

            if (fromBalance == null) {
                throw new SQLException("Счёт " + fromId + " не найден");
            }
            if (fromBalance.compareTo(sum) < 0) {
                throw new SQLException("Недостаточно средств на счёте " + fromId
                        + " (баланс " + fromBalance + ", требуется " + sum + ")");
            }

            // 2. Проверить, что счёт-получатель существует
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT 1 FROM accounts WHERE id = ?")) {
                pstmt.setInt(1, toId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Счёт-получатель " + toId + " не найден");
                    }
                }
            }

            // 3. Списать с источника
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE id = ?")) {
                pstmt.setBigDecimal(1, sum);
                pstmt.setInt(2, fromId);
                pstmt.executeUpdate();
            }

            // 4. Зачислить получателю
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE id = ?")) {
                pstmt.setBigDecimal(1, sum);
                pstmt.setInt(2, toId);
                pstmt.executeUpdate();
            }

            conn.commit();
            System.out.printf("  ✓ Переведено %s со счёта %d на счёт %d%n", sum, fromId, toId);

        } catch (SQLException e) {
            try {
                conn.rollback();
                System.out.println("  ✗ Откат: " + e.getMessage());
            } catch (SQLException rollbackEx) {
                System.out.println("  ✗✗ Ошибка отката: " + rollbackEx.getMessage());
            }
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Не удалось вернуть autoCommit: " + e.getMessage());
            }
        }
    }
}
