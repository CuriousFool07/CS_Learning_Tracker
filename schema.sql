-- =============================================
--  CS Learning Tracker — MySQL Schema
--  (Run manually OR let Spring Boot auto-create)
-- =============================================

CREATE DATABASE IF NOT EXISTS learning_tracker;
USE learning_tracker;

-- ── Weeks ────────────────────────────────────
CREATE TABLE IF NOT EXISTS weeks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    label       VARCHAR(100)   NOT NULL,          -- "Week 1 – May 2026"
    start_date  DATE           NOT NULL,           -- Monday
    end_date    DATE           NOT NULL,           -- Sunday
    month       INT            NOT NULL,           -- 1–12
    year        INT            NOT NULL,
    INDEX idx_week_month_year (month, year),
    INDEX idx_week_start      (start_date)
);

-- ── Tasks ────────────────────────────────────
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    week_id     BIGINT         NOT NULL,
    title       VARCHAR(255)   NOT NULL,
    description VARCHAR(500),
    day         ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY',
                     'FRIDAY','SATURDAY','SUNDAY') NOT NULL,
    status      ENUM('COMPLETED','PARTIALLY_DONE','NOT_DONE')
                               NOT NULL DEFAULT 'NOT_DONE',
    category    ENUM('DSA','BACKEND','CS_FUNDAMENTALS','PROJECT','OTHER')
                               NOT NULL DEFAULT 'OTHER',
    CONSTRAINT fk_task_week
        FOREIGN KEY (week_id) REFERENCES weeks(id)
        ON DELETE CASCADE,
    INDEX idx_task_week  (week_id),
    INDEX idx_task_day   (day),
    INDEX idx_task_status(status)
);

-- ── Sample data (optional) ───────────────────
-- INSERT INTO weeks (label, start_date, end_date, month, year)
-- VALUES ('Week 1 – May 2026', '2026-05-04', '2026-05-10', 5, 2026);

-- INSERT INTO tasks (week_id, title, description, day, status, category) VALUES
-- (1, 'Solve 3 LeetCode easy problems',  'Arrays & Hashing', 'MONDAY',    'COMPLETED',     'DSA'),
-- (1, 'Study Spring Boot REST APIs',     'Chapter 4–5',      'MONDAY',    'COMPLETED',     'BACKEND'),
-- (1, 'Study OS – Process Scheduling',   'GATE notes',       'TUESDAY',   'PARTIALLY_DONE','CS_FUNDAMENTALS'),
-- (1, 'Work on backend project',         'Auth module',      'WEDNESDAY', 'NOT_DONE',      'PROJECT');
