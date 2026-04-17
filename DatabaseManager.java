package main.java.com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:performance.db";

    public DatabaseManager() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS performance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                number_n INTEGER NOT NULL,
                time_sec REAL NOT NULL,
                result_number INTEGER NOT NULL
            );
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<PerformanceRecord> getAllRecords() {
        List<PerformanceRecord> list = new ArrayList<>();
        String sql = "SELECT id, number_n, time_sec, result_number FROM performance ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new PerformanceRecord(
                        rs.getInt("id"),
                        rs.getInt("number_n"),
                        rs.getDouble("time_sec"),
                        rs.getLong("result_number")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addRecord(PerformanceRecord record) {
        String sql = "INSERT INTO performance(number_n, time_sec, result_number) VALUES(?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, record.getNumberN());
            pstmt.setDouble(2, record.getTimeSec());
            pstmt.setLong(3, record.getResultNumber());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRecord(PerformanceRecord record) {
        String sql = "UPDATE performance SET number_n = ?, time_sec = ?, result_number = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, record.getNumberN());
            pstmt.setDouble(2, record.getTimeSec());
            pstmt.setLong(3, record.getResultNumber());
            pstmt.setInt(4, record.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRecord(int id) {
        String sql = "DELETE FROM performance WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}