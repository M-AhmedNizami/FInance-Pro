package com.mycompany.finance_management_system;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;


public class PlanLedger {

    public static final String CATEGORY = "Future Plans";

    private static int categoryId(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT category_id FROM Categories WHERE category_name = ? LIMIT 1")) {
            ps.setString(1, CATEGORY);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Categories (user_id, category_name, type) VALUES (NULL, ?, 'Expense')",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, CATEGORY);
            ps.executeUpdate();
            ResultSet k = ps.getGeneratedKeys();
            if (k.next()) return k.getInt(1);
        }
        throw new SQLException("Could not create the 'Future Plans' category.");
    }

    /** type must be "Income" or "Expense"; amount must be positive. Dated today. */
    public static void addTransfer(Connection c, int userId, String type,
                                   BigDecimal amount, String description) throws SQLException {
        int catId = categoryId(c);
        String sql = "INSERT INTO Transactions (user_id, account_id, category_id, amount, "
                + "transaction_type, description, transaction_date) "
                + "VALUES (?, (SELECT account_id FROM Accounts WHERE user_id = ? LIMIT 1), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, catId);
            ps.setBigDecimal(4, amount);
            ps.setString(5, type);
            ps.setString(6, description);
            ps.setDate(7, java.sql.Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        }
    }

    /** Income minus expense of the current calendar month. */
    public static BigDecimal currentMonthBalance(Connection c, int userId) throws SQLException {
        LocalDate now = LocalDate.now();
        String sql = "SELECT COALESCE(SUM(CASE WHEN transaction_type = 'Income' THEN amount ELSE -amount END), 0) "
                + "FROM Transactions WHERE user_id = ? AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, now.getYear());
            ps.setInt(3, now.getMonthValue());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBigDecimal(1);
        }
        return BigDecimal.ZERO;
    }
}
