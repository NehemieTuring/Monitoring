CREATE TABLE IF NOT EXISTS settings (
    key TEXT PRIMARY KEY,
    value TEXT
);

CREATE TABLE IF NOT EXISTS tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    importance INTEGER DEFAULT 3,
    urgency INTEGER DEFAULT 3,
    duration_est INTEGER DEFAULT 0, -- in minutes
    duration_real INTEGER DEFAULT 0, -- in seconds
    due_date TEXT, -- ISO format
    parent_id INTEGER,
    status TEXT DEFAULT 'TODO', -- TODO, IN_PROGRESS, DONE
    objective_id INTEGER,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    notifications_enabled INTEGER DEFAULT 1,
    notification_mode TEXT DEFAULT 'AUTO', -- AUTO, MANUAL
    custom_frequency INTEGER DEFAULT 60, -- in minutes
    FOREIGN KEY(parent_id) REFERENCES tasks(id),
    FOREIGN KEY(objective_id) REFERENCES objectives(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS sessions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT,
    planned_duration INTEGER DEFAULT 0, -- in minutes
    real_duration INTEGER DEFAULT 0, -- in seconds
    status TEXT DEFAULT 'PLANNED', -- PLANNED, ACTIVE, PAUSED, COMPLETED
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    due_date TEXT, -- New: session deadline
    notifications_enabled INTEGER DEFAULT 1,
    notification_mode TEXT DEFAULT 'AUTO',
    custom_frequency INTEGER DEFAULT 60
);

CREATE TABLE IF NOT EXISTS session_tasks (
    session_id INTEGER,
    task_id INTEGER,
    execution_order INTEGER,
    PRIMARY KEY(session_id, task_id),
    FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE CASCADE,
    FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS objectives (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    target_tasks_count INTEGER DEFAULT 0,
    completed_tasks_count INTEGER DEFAULT 0,
    start_date TEXT,
    end_date TEXT, -- deadline
    notifications_enabled INTEGER DEFAULT 1,
    notification_mode TEXT DEFAULT 'AUTO',
    custom_frequency INTEGER DEFAULT 60
);

CREATE TABLE IF NOT EXISTS schedule (
    hour INTEGER PRIMARY KEY,
    monday TEXT DEFAULT '',
    tuesday TEXT DEFAULT '',
    wednesday TEXT DEFAULT '',
    thursday TEXT DEFAULT '',
    friday TEXT DEFAULT '',
    saturday TEXT DEFAULT '',
    sunday TEXT DEFAULT ''
);

CREATE TABLE IF NOT EXISTS notifications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type TEXT NOT NULL, -- TASK, OBJECTIVE, SESSION
    element_id INTEGER NOT NULL,
    date_notification TEXT NOT NULL,
    element_deadline TEXT,
    message TEXT,
    sent INTEGER DEFAULT 0,
    deleted INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS realizations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    date_realization TEXT DEFAULT (datetime('now', 'localtime'))
);

CREATE TABLE IF NOT EXISTS rules (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    date_creation TEXT DEFAULT (datetime('now', 'localtime'))
);
