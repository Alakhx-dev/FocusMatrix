# FocusMatrix: Algorithmic Time Management & Task Prioritization System

> **B.Tech Project Review 2 — Java Servlet, Database & UI/UX Architecture (Topic #63)**  
> **Team:** Byte Builder  
> **Members:** Anshu (`anshubksc90_tech`), Harsh (`harsh152005`), and Aryan (`AryanScript`)  
> **School:** School of Computing Science and Engineering (SCSE), Galgotias University

## Project Overview

FocusMatrix helps students and developers manage tasks, decide what to work on first, and protect time for focused work. It combines:

1. **Eisenhower prioritization** that ranks tasks by importance, urgency, and deadline.
2. **Web and desktop interfaces** using a responsive web UI and a Java Swing GUI.
3. **Java Servlet endpoints** for managing tasks, statuses, sprints, and time logs.
4. **A Pomodoro timer** with synchronized pause and resume controls.

## Technology

- Java and Java Swing
- Java Servlets
- JDBC and MySQL
- HTML and CSS
- Java threads and synchronization

## Review 2 Highlights

- Servlet classes support task, status, sprint, and time-log operations.
- JDBC DAOs provide database access using parameterized `PreparedStatement` queries.
- The interface is available as a responsive website and a Swing desktop application.
- The project includes an automated test suite.

## Team Contributions

| Team Member | Contribution |
|---|---|
| **Anshu** (`anshubksc90_tech`) | Project team member; add the specific modules or tasks you completed here. |
| **Harsh** (`harsh152005`) | Lead Developer and System Architect; add or confirm module ownership here. |
| **Aryan** (`AryanScript`) | Documentation and collaboration QA; add or confirm module ownership here. |
| **Alakh Niranjan** (`Alakhx-dev`) | Project team member. |

## Pull Request

The team used a GitHub pull request to integrate and review project changes.

- **Pull request:** [PR #1](<REPLACE_WITH_PULL_REQUEST_URL>)
- **Purpose:** Integrate project documentation and related FocusMatrix updates.
- **Review:** Update this section with the actual review and merge status.

## Setup

### Requirements

- JDK 17 or later
- MySQL Server 8.0, if using database persistence

### Database

Run [`database/schema.sql`](database/schema.sql) to create the database schema and seed data.

### Compile

```bat
compile.bat
