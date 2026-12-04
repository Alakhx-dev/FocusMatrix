# FocusMatrix: Algorithmic Time Management & Task Prioritization System

> **B.Tech Project Review 2 — Java Servlet, Database & UI/UX Architecture (Topic #63)**  
> **Team Name:** Byte Builder (`harsh152005` & `AryanScript`)  
> **School:** School of Computing Science and Engineering (SCSE), Galgotias University  

---

## 📌 1. Project Overview & Problem Statement

Modern students and developers suffer from **decision fatigue**, **urgency blindness**, and **unstructured multitasking**. Traditional to-do lists treat every task equally instead of guiding execution priority and protecting deep work.

**FocusMatrix** solves this through a **4-Tier Full-Stack Java System** combining:
1. **Dynamic 2×2 Eisenhower Prioritization Engine:** Algorithmic ranking driven by importance, urgency, and deadline decay.
2. **Dual Client Architecture:** Modern responsive Web UI (`index.html` + Light/Dark CSS3 themes) **and** a Java Swing Desktop GUI (`FocusMatrixGUI.java`) sharing the same JDBC backend.
3. **Standard Java Servlet REST Layer:** `TaskServlet`, `TaskStatusServlet`, `SprintServlet`, and `TimeLogServlet` mapped via `@WebServlet` and `WebContent/WEB-INF/web.xml`.
4. **Multithreaded Deep-Work Engine:** Background `PomodoroTimerThread` with `synchronized` pause/resume controls and ambient Web Audio frequencies.

---

## 🏆 2. Review 2 Evaluation Rubric Mapping

| Review 2 Rubric Criterion | Implementation in FocusMatrix | Key Source Files |
| :--- | :--- | :--- |
| **Servlet Implementation (10 M)** | • 4 standard `javax.servlet.http.HttpServlet` classes (`doGet`, `doPost`, `doPut`, `doDelete`)<br>• `@WebServlet` annotations + `WebContent/WEB-INF/web.xml` deployment descriptor<br>• Zero-setup `FocusWebServer.ServletBridgeHandler` invoking `servlet.service()` on Port 8080 | [`TaskServlet.java`](src/com/focusmatrix/servlet/TaskServlet.java)<br>[`TaskStatusServlet.java`](src/com/focusmatrix/servlet/TaskStatusServlet.java)<br>[`SprintServlet.java`](src/com/focusmatrix/servlet/SprintServlet.java)<br>[`TimeLogServlet.java`](src/com/focusmatrix/servlet/TimeLogServlet.java)<br>[`web.xml`](WebContent/WEB-INF/web.xml) |
| **Code Quality & Testing (10 M / 5 M)** | • Clean 7-package modular architecture with Javadoc comments<br>• Automated 10-case Unit & Integration Test Suite (`FocusMatrixTestSuite`) verifying OOP, Formula, Collections, Threads & all 4 Servlets (`10/10 PASS`) | [`FocusMatrixTestSuite.java`](test/com/focusmatrix/FocusMatrixTestSuite.java)<br>[`run_tests.bat`](run_tests.bat)<br>[`compile.bat`](compile.bat) |
| **Database Design & JDBC Connectivity** | • Normalized 3-table MySQL 8.0 schema (`users`, `tasks`, `timelogs` with `ON DELETE CASCADE`)<br>• Thread-safe Singleton `DBConnection` + `GenericDAO<T>`, `TaskDAO`, `TimeLogDAO`, `UserDAO` using parameterized `PreparedStatement` | [`schema.sql`](database/schema.sql)<br>[`DBConnection.java`](src/com/focusmatrix/database/DBConnection.java)<br>[`TaskDAO.java`](src/com/focusmatrix/database/TaskDAO.java)<br>[`UserDAO.java`](src/com/focusmatrix/database/UserDAO.java) |
| **UI, Aesthetics & Responsiveness** | • Dual Light & Dark Cyberpunk web themes, Focus Ring HUD & Micro-Steps checklist<br>• CSS3 responsive `@media` breakpoints (`1040px`, `860px`, `768px`) + Desktop Swing `JFrame`/`JTable` | [`index.html`](index.html)<br>[`style.css`](style.css)<br>[`FocusMatrixGUI.java`](src/com/focusmatrix/gui/FocusMatrixGUI.java) |
| **Teamwork & Collaboration (5 M)** | • Collaborative GitHub workflow with PR integration (`PR #1`) and clear module ownership across Team Byte Builder | [`PROJECT_DOCUMENTATION.md`](PROJECT_DOCUMENTATION.md) |
| **Innovation / Extra Effort (2 M)** | • Dual Web + Desktop Swing Clients on shared DAOs<br>• Embedded `ServletBridgeHandler` + Web Audio Binaural Soundscapes (`40Hz`, `10Hz`, `432Hz`) | [`FocusWebServer.java`](src/com/focusmatrix/web/FocusWebServer.java)<br>[`PomodoroTimerThread.java`](src/com/focusmatrix/concurrency/PomodoroTimerThread.java) |

---

## 🏗️ 3. System Architecture

```text
+------------------------------------------------------------------------+
|                TIER 1: PRESENTATION (Dual Client UI)                   |
|  • Responsive Web UI (index.html, style.css @media, Light/Dark Modes)  |
|  • Java Swing Desktop Client (FocusMatrixGUI.java - JFrame & JTable)   |
+------------------------------------------------------------------------+
                                   |
                       HTTP / REST (JSON + CORS)
                                   v
+------------------------------------------------------------------------+
|               TIER 2: JAVA SERVLET & CONTAINER LAYER                   |
|  • FocusWebServer (Port 8080 - ServletBridgeHandler -> HttpServlet)    |
|  • TaskServlet (/api/tasks)      • TaskStatusServlet (/api/tasks/status)|
|  • SprintServlet (/api/sprint)   • TimeLogServlet (/api/timelogs)      |
|  • Deployment Descriptor: WebContent/WEB-INF/web.xml                   |
+------------------------------------------------------------------------+
                                   |
                                   v
+------------------------------------------------------------------------+
|            TIER 3: ENGINE, COLLECTIONS & CONCURRENCY                   |
|  • PriorityEngine (PriorityQueue + Stream API Partitioning)            |
|  • TaskRepository<T extends AbstractTask> (HashMap O(1) Cache)         |
|  • PomodoroTimerThread (Thread with synchronized wait()/notifyAll())   |
+------------------------------------------------------------------------+
                                   |
                       JDBC (PreparedStatement)
                                   v
+------------------------------------------------------------------------+
|                  TIER 4: DATA TIER (MySQL 8.0)                         |
|  • DBConnection (Synchronized Singleton) & GenericDAO<T>               |
|  • Tables: users (XP & Streaks) | tasks (Indexed) | timelogs (FK Cascade)|
+------------------------------------------------------------------------+
```

---

## 📐 4. Mathematical Priority Scoring Formula

$$\text{Priority Score} = (\text{Importance} \times 3.0) + \left(\frac{10.0}{\text{Days Remaining} + 1.0}\right) + (\text{Urgency} \times 2.0)$$

* **Q1 · DO FIRST** (`Imp >= 3, Urg >= 3`): Critical deadlines requiring immediate deep work.
* **Q2 · SCHEDULE** (`Imp >= 3, Urg < 3`): High-impact strategic study & project milestones.
* **Q3 · DELEGATE / BATCH** (`Imp < 3, Urg >= 3`): Urgent administrative or coordination tasks.
* **Q4 · ELIMINATE** (`Imp < 3, Urg < 3`): Low-impact clutter deferred or pruned.

---

## 🎨 5. User Interface & Swing Desktop Previews

| Light Mode Web UI | Dark Cyberpunk Web UI | Swing Desktop GUI Client |
| :---: | :---: | :---: |
| ![Light Mode](FocusMatrix_Website_Preview.png) | ![Dark Mode](FocusMatrix_NightMode_Desktop.png) | ![Desktop GUI](FocusMatrix_Desktop_GUI.png) |

---

## 🚀 6. Setup, Requirements & Execution Guide

### Prerequisites
* **Java Development Kit (JDK 17+)** (tested on JDK 26)
* **MySQL Server 8.0** running on `localhost:3306` *(Optional: Servlets & GUI gracefully fall back to in-memory cache when offline)*

### 1. Database Setup (One-Time)
Run [`database/schema.sql`](database/schema.sql) in MySQL Workbench or CLI to create `focusmatrix_db` (`users`, `tasks`, `timelogs`) with seed data.

### 2. Compile All Modules (Servlets, Core, GUI & Tests)
```bat
compile.bat
```

### 3. Run Automated Verification Tests (10/10 Cases)
```bat
run_tests.bat
```

### 4. Launch Either Interface
* **Web & Servlet Server (`http://localhost:8080`):** Double-click **`run_server.bat`**
* **Java Swing Desktop Client:** Double-click **`run_gui.bat`**

---

## 📁 7. Project Structure

```text
Time_Management_Task_Prioritization_System/
├── database/
│   ├── schema.sql                       # Normalized 3-table MySQL DDL + Seed Data
│   └── seed_all_quadrants.sql           # Active 4-quadrant test records
├── lib/
│   ├── mysql-connector-j-8.4.0.jar      # MySQL 8.0 JDBC Driver
│   └── servlet-api.jar                  # Standard javax.servlet.http APIs
├── WebContent/WEB-INF/
│   └── web.xml                          # Servlet 4.0 Deployment Descriptor
├── src/com/focusmatrix/
│   ├── Main.java                        # CLI diagnostics & Servlet server launcher
│   ├── concurrency/
│   │   └── PomodoroTimerThread.java     # Synchronized worker thread timer
│   ├── database/
│   │   ├── DBConnection.java            # Singleton JDBC connection manager
│   │   ├── GenericDAO.java              # Generic CRUD interface
│   │   ├── TaskDAO.java                 # Task CRUD & TimeLog coordination
│   │   ├── TimeLogDAO.java              # Deep-work sprint persistence
│   │   └── UserDAO.java                 # User XP & streak JDBC persistence
│   ├── engine/
│   │   ├── PriorityEngine.java          # PriorityQueue & Stream partitioning
│   │   └── TaskRepository.java          # Generic <T> repository with HashMap cache
│   ├── exception/
│   │   └── InvalidTaskException.java    # Checked domain validation exception
│   ├── gui/
│   │   └── FocusMatrixGUI.java          # Swing JFrame, JTable & ActionListener UI
│   ├── model/
│   │   ├── Prioritizable.java           # Priority contract interface
│   │   ├── AbstractTask.java            # Abstract base entity (Comparable)
│   │   ├── Task.java                    # Concrete Task with scoring & quadrants
│   │   └── TimeLog.java                 # Focus session domain entity
│   ├── servlet/
│   │   ├── ServletSupport.java          # Shared JSON/CORS/parameter utilities
│   │   ├── TaskServlet.java             # @WebServlet("/api/tasks")
│   │   ├── TaskStatusServlet.java       # @WebServlet("/api/tasks/status")
│   │   ├── SprintServlet.java           # @WebServlet("/api/sprint")
│   │   └── TimeLogServlet.java          # @WebServlet("/api/timelogs")
│   └── web/
│       └── FocusWebServer.java          # Embedded ServletBridgeHandler & Static Host
├── test/com/focusmatrix/
│   └── FocusMatrixTestSuite.java        # Automated 10-case Unit & Servlet Test Suite
├── index.html                           # Responsive frontend UI
├── style.css                            # Light/Dark themes & @media breakpoints
├── compile.bat                          # 1-click full compilation script
├── run_tests.bat                        # 1-click test runner
├── run_server.bat                       # 1-click Servlet server launcher
├── run_gui.bat                          # 1-click Swing Desktop GUI launcher
├── FocusMatrix_Review2_Presentation.pdf # Official Review 2 Presentation Deck
└── README.md                            # Architecture, setup & rubric documentation
```

---

## 👥 8. Teamwork & Module Contributions (Team Byte Builder)

| Team Member | Role & Ownership | Key Contributions |
| :--- | :--- | :--- |
| **Harsh** (`harsh152005`) | Lead Developer & System Architect | Designed 4-tier architecture, Servlet layer (`TaskServlet`, `TaskStatusServlet`, `SprintServlet`, `TimeLogServlet`), MySQL schema & DAOs, Swing `FocusMatrixGUI`, `PomodoroTimerThread`, Web UI & Test Suite |
| **AryanScript** | Documentation & Collaboration QA | Authored and merged `PROJECT_DOCUMENTATION.md` via Pull Request `#1`, verified specification consistency & test QA |
