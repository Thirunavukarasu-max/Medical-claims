package com.claims.automation.db;

import com.claims.automation.config.ConfigReader;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseUtils {
    private static final List<ClaimRecord> MOCK_CLAIMS = new ArrayList<>();
    private static volatile boolean mockMode;

    private DatabaseUtils() {
    }

    public static synchronized void initialize() {
        mockMode = ConfigReader.getBoolean("db.mock.mode");
        if (!mockMode) {
            try (Connection connection = openConnection()) {
                seedMySql(connection);
                return;
            } catch (SQLException exception) {
                if (!ConfigReader.getBoolean("db.mock.fallback")) {
                    throw new IllegalStateException("MySQL initialization failed and fallback is disabled.", exception);
                }
                System.err.println("MySQL unavailable; using in-memory DB fallback: " + exception.getMessage());
                mockMode = true;
            }
        }

        synchronized (MOCK_CLAIMS) {
            if (MOCK_CLAIMS.isEmpty()) {
                MOCK_CLAIMS.add(new ClaimRecord("PAT-SEED", "POL-SEED", new BigDecimal("25.00"), "Pending"));
            }
        }
    }

    private static void seedMySql(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM claims")) {
            resultSet.next();
            if (resultSet.getLong(1) == 0) {
                insert(connection, "PAT-SEED", "POL-SEED", new BigDecimal("25.00"), "Pending");
            }
        }
    }

    public static void insertClaim(String patientId, String policyNumber, BigDecimal amount, String status) {
        if (mockMode) {
            synchronized (MOCK_CLAIMS) {
                MOCK_CLAIMS.add(new ClaimRecord(patientId, policyNumber, amount, status));
            }
            return;
        }
        try (Connection connection = openConnection()) {
            insert(connection, patientId, policyNumber, amount, status);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to insert the claim into MySQL.", exception);
        }
    }

    private static void insert(Connection connection, String patientId, String policyNumber,
                               BigDecimal amount, String status) throws SQLException {
        String sql = "INSERT INTO claims (patient_id, policy_number, claim_amount, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, patientId);
            statement.setString(2, policyNumber);
            statement.setBigDecimal(3, amount);
            statement.setString(4, status);
            statement.executeUpdate();
        }
    }

    public static boolean verifyClaim(String patientId, String policyNumber, BigDecimal amount, String status) {
        if (mockMode) {
            synchronized (MOCK_CLAIMS) {
                return MOCK_CLAIMS.stream().anyMatch(claim ->
                        claim.patientId().equals(patientId)
                                && claim.policyNumber().equals(policyNumber)
                                && claim.amount().compareTo(amount) == 0
                                && claim.status().equals(status));
            }
        }

        String sql = "SELECT 1 FROM claims WHERE patient_id = ? AND policy_number = ? "
                + "AND claim_amount = ? AND status = ? LIMIT 1";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, patientId);
            statement.setString(2, policyNumber);
            statement.setBigDecimal(3, amount);
            statement.setString(4, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to verify the claim in MySQL.", exception);
        }
    }

    public static boolean isMockMode() {
        return mockMode;
    }

    private static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.get("db.url"),
                ConfigReader.get("db.username"),
                ConfigReader.get("db.password"));
    }

    private record ClaimRecord(String patientId, String policyNumber, BigDecimal amount, String status) {
    }
}
