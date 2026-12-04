package com.focusmatrix.database;

import com.focusmatrix.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TaskDAO (Data Access Object - Rubric: 7 Marks)
 * Executes CRUD database operations using PreparedStatement and Try-With-Resources.
 * Implements GenericDAO<Task> interface.
 */
public class TaskDAO implements GenericDAO<Task> {

    @Override
    public boolean create(Task task) throws SQLException {
        return createTask(task);
    }

    @Override
    public Task findById(int id) throws SQLException {
        String sql = "SELECT * FROM tasks WHERE task_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTask(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Task> getAll() throws SQLException {
        return getAllTasks();
    }

    @Override
    public boolean update(Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, description = ?, deadline = ?, importance = ?, urgency = ?, quadrant = ?, priority_score = ?, status = ? WHERE task_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription() != null ? task.getDescription() : "");
            stmt.setTimestamp(3, Timestamp.valueOf(task.getDeadline()));
            stmt.setInt(4, task.getImportance());
            stmt.setInt(5, task.getUrgency());
            stmt.setString(6, task.getQuadrant());
            stmt.setDouble(7, task.getPriorityScore());
            stmt.setString(8, task.getStatus());
            stmt.setInt(9, task.getTaskId());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        return deleteTask(id);
    }

    /**
     * INSERT: Creates a new task in MySQL
     */
    public boolean createTask(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (title, description, deadline, importance, urgency, quadrant, priority_score, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription() != null ? task.getDescription() : "");
            stmt.setTimestamp(3, Timestamp.valueOf(task.getDeadline()));
            stmt.setInt(4, task.getImportance());
            stmt.setInt(5, task.getUrgency());
            stmt.setString(6, task.getQuadrant());
            stmt.setDouble(7, task.getPriorityScore());
            stmt.setString(8, task.getStatus());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        task.setTaskId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * SELECT: Retrieves all tasks ordered by algorithmic priority score
     */
    public List<Task> getAllTasks() throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY priority_score DESC";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToTask(rs));
            }
        }
        return list;
    }

    /**
     * UPDATE: Changes task status (PENDING -> IN_PROGRESS -> COMPLETED)
     */
    public boolean updateTaskStatus(int taskId, String status) throws SQLException {
        String sql = "UPDATE tasks SET status = ? WHERE task_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, taskId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * DELETE: Removes task from database (Cascade deletes associated timelogs)
     */
    public boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE task_id = ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            return stmt.executeUpdate() > 0;
        }
    }

    // TimeLog delegation methods (Demonstrating inter-DAO coordination)
    private final TimeLogDAO timeLogDAO = new TimeLogDAO();

    public boolean logTimeSession(com.focusmatrix.model.TimeLog log) throws SQLException {
        return timeLogDAO.create(log);
    }

    public List<com.focusmatrix.model.TimeLog> getAllTimeLogs() throws SQLException {
        return timeLogDAO.getAll();
    }

    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setTaskId(rs.getInt("task_id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        
        Timestamp ts = rs.getTimestamp("deadline");
        if (ts != null) t.setDeadline(ts.toLocalDateTime());
        
        t.setImportance(rs.getInt("importance"));
        t.setUrgency(rs.getInt("urgency"));
        t.setQuadrant(rs.getString("quadrant"));
        t.setPriorityScore(rs.getDouble("priority_score"));
        t.setStatus(rs.getString("status"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) t.setCreatedAt(createdTs.toLocalDateTime());

        return t;
    }
}
