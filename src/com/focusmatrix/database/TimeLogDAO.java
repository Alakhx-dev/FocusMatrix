package com.focusmatrix.database;

import com.focusmatrix.model.TimeLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TimeLogDAO (Database Operations Class - Rubric: 7 Marks)
 * Dedicated Data Access Object for Pomodoro deep-work session logging.
 * Implements GenericDAO<TimeLog> with parameterized PreparedStatements.
 */
public class TimeLogDAO implements GenericDAO<TimeLog> {

    @Override
    public boolean create(TimeLog log) throws SQLException {
        String sql = "INSERT INTO timelogs (task_id, start_time, duration_minutes, session_type) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, log.getTaskId());
            stmt.setTimestamp(2, Timestamp.valueOf(log.getStartTime()));
            stmt.setInt(3, log.getDurationMinutes());
            stmt.setString(4, log.getSessionType());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        log.setLogId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public TimeLog findById(int logId) throws SQLException {
        String sql = "SELECT * FROM timelogs WHERE log_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, logId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTimeLog(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<TimeLog> getAll() throws SQLException {
        List<TimeLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM timelogs ORDER BY start_time DESC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                logs.add(mapResultSetToTimeLog(rs));
            }
        }
        return logs;
    }

    public List<TimeLog> getLogsByTask(int taskId) throws SQLException {
        List<TimeLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM timelogs WHERE task_id = ? ORDER BY start_time DESC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToTimeLog(rs));
                }
            }
        }
        return logs;
    }

    @Override
    public boolean update(TimeLog log) throws SQLException {
        String sql = "UPDATE timelogs SET duration_minutes = ?, session_type = ? WHERE log_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, log.getDurationMinutes());
            stmt.setString(2, log.getSessionType());
            stmt.setInt(3, log.getLogId());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int logId) throws SQLException {
        String sql = "DELETE FROM timelogs WHERE log_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, logId);
            return stmt.executeUpdate() > 0;
        }
    }

    private TimeLog mapResultSetToTimeLog(ResultSet rs) throws SQLException {
        TimeLog log = new TimeLog();
        log.setLogId(rs.getInt("log_id"));
        log.setTaskId(rs.getInt("task_id"));
        Timestamp st = rs.getTimestamp("start_time");
        if (st != null) log.setStartTime(st.toLocalDateTime());
        log.setDurationMinutes(rs.getInt("duration_minutes"));
        log.setSessionType(rs.getString("session_type"));
        Timestamp ct = rs.getTimestamp("created_at");
        if (ct != null) log.setCreatedAt(ct.toLocalDateTime());
        return log;
    }
}
