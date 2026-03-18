# CS Learning Tracker
### A full-stack weekly & monthly learning progress tracker

**Stack:** Java 17 · Spring Boot 3 · MySQL · Plain HTML/CSS/JS

---

## Project Structure

```
learning-tracker/
├── backend/                        ← Spring Boot REST API
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/learningtracker/
│       │   ├── LearningTrackerApplication.java
│       │   ├── config/CorsConfig.java
│       │   ├── controller/
│       │   │   ├── WeekController.java
│       │   │   └── TaskController.java
│       │   ├── dto/
│       │   │   ├── WeekDTO.java
│       │   │   ├── TaskDTO.java
│       │   │   └── ProgressDTO.java
│       │   ├── model/
│       │   │   ├── Week.java
│       │   │   └── Task.java
│       │   ├── repository/
│       │   │   ├── WeekRepository.java
│       │   │   └── TaskRepository.java
│       │   └── service/
│       │       ├── WeekService.java
│       │       └── TaskService.java
│       └── resources/
│           └── application.properties
│
├── frontend/                       ← Plain HTML/CSS/JS UI
│   ├── index.html
│   ├── styles/
│   │   └── main.css
│   └── src/
│       └── app.js
│
├── schema.sql                      ← MySQL schema reference
├── start-backend.bat               ← Windows: build & run backend
├── start-frontend.bat              ← Windows: open frontend in browser
└── README.md
```

---

## Prerequisites

| Tool     | Version  | Check with          |
|----------|----------|---------------------|
| Java     | 17+      | `java -version`     |
| Maven    | 3.6+     | `mvn -version`      |
| MySQL    | 8.0+     | `mysql --version`   |

---

## Setup & Run (Step-by-Step)

### Step 1 — Set up the MySQL database

Open **MySQL Command Line Client** or **MySQL Workbench** and run:

```sql
CREATE DATABASE IF NOT EXISTS learning_tracker;
```

That's it — Spring Boot will create all tables automatically on first run.

> Or run the full `schema.sql` file if you want to see the schema manually:
> `mysql -u root -p < schema.sql`

---

### Step 2 — Configure your MySQL password

Open `backend/src/main/resources/application.properties` and change:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password_here
```

Replace `your_mysql_password_here` with your actual MySQL root password.

> If your MySQL username is not `root`, update that too.

---

### Step 3 — Start the backend

**Option A — Double-click the batch file:**
```
start-backend.bat
```

**Option B — Run manually in Command Prompt:**
```cmd
cd backend
mvn clean package -DskipTests
java -jar target\learning-tracker-0.0.1-SNAPSHOT.jar
```

You should see:
```
Started LearningTrackerApplication in X.XXX seconds
Tomcat started on port(s): 8080
```

Keep this window open — the backend must stay running.

---

### Step 4 — Open the frontend

**Option A — Double-click:**
```
start-frontend.bat
```

**Option B — Open manually:**
Navigate to the `frontend/` folder and open `index.html` in **Chrome or Edge**.

> ⚠️ Do NOT use Firefox for opening local files with ES modules — use Chrome or Edge.
> If you get a CORS/module error, use VS Code's Live Server extension instead (see below).

---

### Alternative: Use VS Code Live Server (Recommended)

1. Install the **Live Server** extension in VS Code
2. Open the `frontend/` folder in VS Code
3. Right-click `index.html` → **Open with Live Server**
4. It will open at `http://127.0.0.1:5500`

---

## REST API Reference

### Weeks

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| GET    | `/api/weeks`                          | Get all weeks            |
| GET    | `/api/weeks/current`                  | Get latest week          |
| GET    | `/api/weeks/{id}`                     | Get week with tasks      |
| POST   | `/api/weeks`                          | Create new week          |
| DELETE | `/api/weeks/{id}`                     | Delete week + all tasks  |
| GET    | `/api/weeks/{id}/progress`            | Weekly progress stats    |
| GET    | `/api/weeks/progress/monthly?month=5&year=2026` | Monthly stats |

### Tasks

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/tasks?weekId=1`     | Get tasks for a week     |
| POST   | `/api/tasks`              | Create task              |
| PATCH  | `/api/tasks/{id}/status`  | Update task status       |
| PUT    | `/api/tasks/{id}`         | Update task details      |
| DELETE | `/api/tasks/{id}`         | Delete task              |

### Example: Create a Week (POST /api/weeks)
```json
{
  "label": "Week 1 – May 2026",
  "startDate": "2026-05-04",
  "endDate": "2026-05-10",
  "month": 5,
  "year": 2026
}
```

### Example: Create a Task (POST /api/tasks)
```json
{
  "weekId": 1,
  "title": "Solve 3 DSA problems",
  "description": "Arrays & Hashing chapter",
  "day": "MONDAY",
  "category": "DSA"
}
```

### Example: Update Task Status (PATCH /api/tasks/1/status)
```json
{
  "status": "COMPLETED"
}
```

Valid status values: `COMPLETED` · `PARTIALLY_DONE` · `NOT_DONE`

Valid category values: `DSA` · `BACKEND` · `CS_FUNDAMENTALS` · `PROJECT` · `OTHER`

Valid day values: `MONDAY` · `TUESDAY` · `WEDNESDAY` · `THURSDAY` · `FRIDAY` · `SATURDAY` · `SUNDAY`

---

## Features Included

- ✅ Create weeks with custom labels and date ranges
- ✅ Add tasks per day with category tags
- ✅ Mark tasks as Completed / Partially Done / Not Done
- ✅ Live progress bar per week
- ✅ Dashboard with today's tasks + donut chart
- ✅ History view — open any past week
- ✅ Monthly stats with bar chart
- ✅ All data persisted in MySQL
- ✅ CORS configured for local development
- ✅ Responsive layout (works on tablet too)

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Access denied for user 'root'` | Wrong MySQL password in `application.properties` |
| `Communications link failure` | MySQL service not running — start it via Services or `net start MySQL80` |
| `Port 8080 already in use` | Change `server.port=8081` in `application.properties` and update `BASE` in `app.js` |
| Blank page / module errors | Open `index.html` via Live Server, not directly as a file |
| CORS error in browser console | Spring Boot not running, or wrong port in `app.js` |

---

## Future Enhancements

- [ ] Streak tracking (consecutive days with completed tasks)
- [ ] Daily productivity score (weighted task completion)
- [ ] Export progress as PDF
- [ ] Email/notification reminders
- [ ] Dark/light theme toggle
