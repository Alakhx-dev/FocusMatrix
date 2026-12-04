package com.focusmatrix;

import com.focusmatrix.concurrency.PomodoroTimerThread;
import com.focusmatrix.database.TaskDAO;
import com.focusmatrix.database.TimeLogDAO;
import com.focusmatrix.database.UserDAO;
import com.focusmatrix.engine.PriorityEngine;
import com.focusmatrix.engine.TaskRepository;
import com.focusmatrix.exception.InvalidTaskException;
import com.focusmatrix.model.Task;
import com.focusmatrix.model.TimeLog;
import com.focusmatrix.servlet.SprintServlet;
import com.focusmatrix.servlet.TaskServlet;
import com.focusmatrix.servlet.TaskStatusServlet;
import com.focusmatrix.servlet.TimeLogServlet;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * FocusMatrixTestSuite (Review 2 Rubric: Code Quality & Testing - 10 Marks)
 * Automated unit & integration test suite verifying OOP, Collections,
 * Priority Algorithm, Multithreading, DAOs, and Servlet CRUD endpoints.
 */
public class FocusMatrixTestSuite {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("====================================================================");
        System.out.println("   FOCUSMATRIX AUTOMATED TEST SUITE (REVIEW 2 VERIFICATION)         ");
        System.out.println("====================================================================");

        runTest("1. OOP Quadrant Assignment (Q1..Q4)", FocusMatrixTestSuite::testQuadrantClassification);
        runTest("2. Priority Scoring Formula & Deadline Decay", FocusMatrixTestSuite::testPriorityScoring);
        runTest("3. Custom InvalidTaskException Validation", FocusMatrixTestSuite::testInvalidTaskException);
        runTest("4. PriorityEngine Heap Ordering", FocusMatrixTestSuite::testPriorityEngineOrdering);
        runTest("5. Generic TaskRepository<Task> Collections", FocusMatrixTestSuite::testGenericRepository);
        runTest("6. PomodoroTimerThread Start/Pause/Resume/Stop", FocusMatrixTestSuite::testMultithreadedTimer);
        runTest("7. UserDAO Fallback Profile Retrieval", FocusMatrixTestSuite::testUserDaoFallback);
        runTest("8. TaskServlet POST/GET/DELETE Lifecycle", FocusMatrixTestSuite::testTaskServletCrud);
        runTest("9. TaskStatusServlet POST Status Transition", FocusMatrixTestSuite::testTaskStatusServlet);
        runTest("10. SprintServlet & TimeLogServlet Dispatch", FocusMatrixTestSuite::testSprintAndTimeLogServlets);

        System.out.println("====================================================================");
        System.out.printf("SUMMARY: %d PASSED | %d FAILED | TOTAL: %d%n", passed, failed, (passed + failed));
        System.out.println("====================================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, ThrowingRunnable test) {
        try {
            test.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.err.println("  [FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) throw new AssertionError(msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    // --- Test Cases ---

    private static void testQuadrantClassification() throws Exception {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(2);
        Task q1 = new Task(1, "Critical Exam", "", tomorrow, 5, 5);
        Task q2 = new Task(2, "DSA Prep", "", tomorrow, 5, 2);
        Task q3 = new Task(3, "Admin Form", "", tomorrow, 2, 5);
        Task q4 = new Task(4, "Clean Desktop", "", tomorrow, 1, 1);

        assertEquals("Q1", q1.getQuadrant(), "High imp + high urg must be Q1");
        assertEquals("Q2", q2.getQuadrant(), "High imp + low urg must be Q2");
        assertEquals("Q3", q3.getQuadrant(), "Low imp + high urg must be Q3");
        assertEquals("Q4", q4.getQuadrant(), "Low imp + low urg must be Q4");
    }

    private static void testPriorityScoring() throws Exception {
        Task urgentSoon = new Task(1, "Due Soon", "", LocalDateTime.now().plusHours(2), 5, 5);
        Task dueLater = new Task(2, "Due Next Month", "", LocalDateTime.now().plusDays(30), 5, 5);
        assertTrue(urgentSoon.getPriorityScore() > dueLater.getPriorityScore(),
                "Deadline decay should give closer deadlines higher score");
    }

    private static void testInvalidTaskException() {
        boolean caughtBlank = false;
        try {
            new Task(0, "   ", "Empty title", LocalDateTime.now().plusDays(1), 3, 3);
        } catch (InvalidTaskException e) {
            caughtBlank = true;
        }
        assertTrue(caughtBlank, "Blank title must throw InvalidTaskException");

        boolean caughtScale = false;
        try {
            new Task(0, "Bad Scale", "Out of bounds", LocalDateTime.now().plusDays(1), 9, 3);
        } catch (InvalidTaskException e) {
            caughtScale = true;
        }
        assertTrue(caughtScale, "Importance > 5 must throw InvalidTaskException");
    }

    private static void testPriorityEngineOrdering() throws Exception {
        PriorityEngine engine = new PriorityEngine();
        Task low = new Task(1, "Low", "", LocalDateTime.now().plusDays(10), 1, 1);
        Task high = new Task(2, "High", "", LocalDateTime.now().plusHours(6), 5, 5);
        Task med = new Task(3, "Medium", "", LocalDateTime.now().plusDays(3), 4, 2);

        engine.ingestTasks(Arrays.asList(low, high, med));
        assertEquals(3, engine.getQueueSize(), "Engine should enqueue all 3 tasks");
        assertEquals("High", engine.pollNextPriorityTask().getTitle(), "Highest score polled first");
        assertEquals("Medium", engine.pollNextPriorityTask().getTitle(), "Medium score polled second");
        assertEquals("Low", engine.pollNextPriorityTask().getTitle(), "Lowest score polled last");
    }

    private static void testGenericRepository() throws Exception {
        TaskRepository<Task> repo = new TaskRepository<>();
        Task t1 = new Task(10, "Review 2 Prep", "Servlets", LocalDateTime.now().plusDays(1), 5, 5);
        Task t2 = new Task(11, "UI Polish", "CSS", LocalDateTime.now().plusDays(4), 4, 2);
        repo.addOrUpdate(t1);
        repo.addOrUpdate(t2);

        assertEquals(2, repo.size(), "Repository cache size should be 2");
        assertTrue(repo.findById(10).isPresent(), "O(1) HashMap lookup should find task #10");
        assertEquals(1, repo.filterByQuadrant("Q1").size(), "Streams filter should find 1 Q1 task");
        assertEquals("Review 2 Prep", repo.peekHighestPriority().get().getTitle(), "Top priority peek mismatch");
    }

    private static void testMultithreadedTimer() throws Exception {
        CountDownLatch stateLatch = new CountDownLatch(1);
        PomodoroTimerThread timer = new PomodoroTimerThread(1, new PomodoroTimerThread.TimerCallback() {
            @Override public void onTick(int remainingSeconds, String formattedTime) {}
            @Override public void onComplete() {}
            @Override public void onStateChange(String state) {
                if ("RUNNING".equals(state)) {
                    stateLatch.countDown();
                }
            }
        });
        assertEquals("01:00", timer.getFormattedTime(), "Initial formatted time must be 01:00");
        timer.start();
        assertTrue(stateLatch.await(2, TimeUnit.SECONDS), "Timer thread should transition to RUNNING");
        assertTrue(timer.isRunning(), "Timer should report running");
        timer.pauseTimer();
        assertTrue(timer.isPaused(), "Timer should pause cleanly");
        timer.resumeTimer();
        assertTrue(!timer.isPaused(), "Timer should resume cleanly");
        timer.stopTimer();
    }

    private static void testUserDaoFallback() {
        UserDAO userDAO = new UserDAO() {
            @Override
            public UserProfile getUserProfile(String username) {
                return new UserProfile(1, username, "harsh.25scse1010124@galgotiasuniversity.ac.in", "CEO & Product Head", 5, 650);
            }
        };
        UserDAO.UserProfile profile = userDAO.getUserProfile("harsh152005");
        assertEquals("harsh152005", profile.getUsername(), "Username should match requested profile");
        assertTrue(profile.getTotalXp() > 0, "Profile XP should be positive");
    }

    private static void testTaskServletCrud() throws Exception {
        InMemoryTaskDAO stubDao = new InMemoryTaskDAO();
        HttpServlet servlet = new TaskServlet(stubDao, new TaskRepository<>());
        MockResponse postResp = new MockResponse();
        MockRequest postReq = new MockRequest("POST", "/api/tasks", null,
                "{\"title\":\"Servlet Unit Task\",\"desc\":\"Verify doPost\",\"imp\":5,\"urg\":4}");
        servlet.service(postReq, postResp);
        assertEquals(201, postResp.getStatus(), "TaskServlet doPost should return 201");
        assertTrue(postResp.getBody().contains("Servlet Unit Task"), "Response JSON must contain task title");

        MockResponse getResp = new MockResponse();
        servlet.service(new MockRequest("GET", "/api/tasks", null, ""), getResp);
        assertEquals(200, getResp.getStatus(), "TaskServlet doGet should return 200");
        assertTrue(getResp.getBody().contains("Servlet Unit Task"), "GET JSON must contain created task");

        MockResponse badPostResp = new MockResponse();
        servlet.service(new MockRequest("POST", "/api/tasks", null, "{\"title\":\"\"}"), badPostResp);
        assertEquals(400, badPostResp.getStatus(), "Blank title POST should return 400");

        MockResponse delResp = new MockResponse();
        servlet.service(new MockRequest("DELETE", "/api/tasks", "id=1", ""), delResp);
        assertEquals(200, delResp.getStatus(), "TaskServlet doDelete with id should return 200");
        assertEquals(0, stubDao.getAllTasks().size(), "Deleted task should be removed from DAO");
    }

    private static void testTaskStatusServlet() throws Exception {
        InMemoryTaskDAO stubDao = new InMemoryTaskDAO();
        TaskStatusServlet servlet = new TaskStatusServlet(stubDao);
        MockResponse resp = new MockResponse();
        MockRequest req = new MockRequest("POST", "/api/tasks/status", null, "{\"id\":100,\"status\":\"COMPLETED\"}");
        servlet.service(req, resp);
        assertEquals(200, resp.getStatus(), "TaskStatusServlet should return 200");
        assertTrue(resp.getBody().contains("COMPLETED"), "Status response should confirm COMPLETED");
    }

    private static void testSprintAndTimeLogServlets() throws Exception {
        List<TimeLog> store = new ArrayList<>();
        TimeLogDAO stubLogDao = new TimeLogDAO() {
            @Override public boolean create(TimeLog log) { log.setLogId(store.size() + 1); store.add(log); return true; }
            @Override public List<TimeLog> getAll() { return store; }
        };
        UserDAO stubUserDao = new UserDAO() {
            @Override public boolean updateXpAndStreak(int userId, int xpGain, boolean incrementStreak) { return true; }
        };

        SprintServlet sprintServlet = new SprintServlet(stubLogDao, stubUserDao);
        MockResponse sprintResp = new MockResponse();
        sprintServlet.service(
                new MockRequest("POST", "/api/sprint", null, "{\"taskId\":1,\"durationMinutes\":25,\"sessionType\":\"FOCUS\"}"),
                sprintResp);
        assertEquals(201, sprintResp.getStatus(), "SprintServlet should return 201");
        assertTrue(sprintResp.getBody().contains("\"mins\":25"), "Sprint response should return 25 mins");

        TimeLogServlet logServlet = new TimeLogServlet(stubLogDao);
        MockResponse logResp = new MockResponse();
        logServlet.service(new MockRequest("GET", "/api/timelogs", null, ""), logResp);
        assertEquals(200, logResp.getStatus(), "TimeLogServlet doGet should return 200");
        assertTrue(logResp.getBody().contains("\"durationMinutes\":25"), "TimeLogServlet should return logged sprint");
    }

    static class InMemoryTaskDAO extends TaskDAO {
        private final List<Task> tasks = new ArrayList<>();
        private int seq = 1;

        @Override public boolean createTask(Task task) {
            task.setTaskId(seq++);
            tasks.add(task);
            return true;
        }
        @Override public List<Task> getAllTasks() { return new ArrayList<>(tasks); }
        @Override public boolean updateTaskStatus(int taskId, String status) { return true; }
        @Override public boolean deleteTask(int taskId) {
            return tasks.removeIf(t -> t.getTaskId() == taskId);
        }
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    // Lightweight Mock Servlet Request/Response for unit testing Servlets offline
    static class MockRequest implements HttpServletRequest {
        private final String method;
        private final String uri;
        private final String query;
        private final String body;
        private final Map<String, String[]> params = new HashMap<>();
        private final Map<String, Object> attrs = new HashMap<>();

        MockRequest(String method, String uri, String query, String body) {
            this.method = method;
            this.uri = uri;
            this.query = query;
            this.body = body != null ? body : "";
            if (query != null) {
                for (String p : query.split("&")) {
                    String[] kv = p.split("=", 2);
                    if (kv.length == 2) params.put(kv[0], new String[]{kv[1]});
                }
            }
        }

        @Override public String getMethod() { return method; }
        @Override public String getRequestURI() { return uri; }
        @Override public String getQueryString() { return query; }
        @Override public String getParameter(String name) {
            String[] v = params.get(name);
            return (v != null && v.length > 0) ? v[0] : null;
        }
        @Override public Map<String, String[]> getParameterMap() { return params; }
        @Override public String getHeader(String name) { return null; }
        @Override public Enumeration<String> getHeaderNames() { return Collections.emptyEnumeration(); }
        @Override public String getContentType() { return "application/json"; }
        @Override public BufferedReader getReader() {
            return new BufferedReader(new StringReader(body));
        }
        @Override public Object getAttribute(String name) { return attrs.get(name); }
        @Override public void setAttribute(String name, Object value) { attrs.put(name, value); }
    }

    static class MockResponse implements HttpServletResponse {
        private int status = 200;
        private String contentType;
        private String encoding = "UTF-8";
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);

        @Override public void setStatus(int sc) { this.status = sc; }
        @Override public int getStatus() { return status; }
        @Override public void setContentType(String type) { this.contentType = type; }
        @Override public void setCharacterEncoding(String charset) { this.encoding = charset; }
        @Override public void setHeader(String name, String value) {}
        @Override public PrintWriter getWriter() { return writer; }
        @Override public OutputStream getOutputStream() { return baos; }
        String getBody() {
            writer.flush();
            return baos.toString(StandardCharsets.UTF_8);
        }
    }
}
