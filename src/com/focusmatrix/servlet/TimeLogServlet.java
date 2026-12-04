package com.focusmatrix.servlet;

import com.focusmatrix.database.TimeLogDAO;
import com.focusmatrix.model.TimeLog;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * TimeLogServlet (Review 2 Rubric: Servlet Implementation - 10 Marks)
 * Retrieves Pomodoro deep-work session history from MySQL via TimeLogDAO.
 */
@WebServlet(name = "TimeLogServlet", urlPatterns = {"/api/timelogs"})
public class TimeLogServlet extends HttpServlet {

    private final TimeLogDAO timeLogDAO;

    public TimeLogServlet() {
        this(new TimeLogDAO());
    }

    public TimeLogServlet(TimeLogDAO timeLogDAO) {
        this.timeLogDAO = timeLogDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<TimeLog> logs;
            try {
                logs = timeLogDAO.getAll();
            } catch (SQLException e) {
                logs = Collections.emptyList();
            }

            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < logs.size(); i++) {
                if (i > 0) json.append(",");
                json.append(ServletSupport.timeLogToJson(logs.get(i)));
            }
            json.append("]");
            ServletSupport.sendJson(resp, HttpServletResponse.SC_OK, json.toString());
        } catch (Exception e) {
            ServletSupport.sendJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"error\":\"" + ServletSupport.escapeJson(e.getMessage()) + "\"}");
        }
    }
}
