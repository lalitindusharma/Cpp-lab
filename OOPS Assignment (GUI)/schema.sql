-- Competitive Exam Preparation Analysis : database script (SQLite)
-- The same statements are executed automatically by DBConnection.initDatabase()

CREATE TABLE IF NOT EXISTS exams (
    exam_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    exam_name  TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS test_records (
    record_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    exam_id     INTEGER NOT NULL,
    subject     TEXT NOT NULL,
    test_date   TEXT NOT NULL,
    marks       REAL NOT NULL,
    max_marks   REAL NOT NULL,
    accuracy    REAL NOT NULL CHECK (accuracy >= 0 AND accuracy <= 100),
    weak_points TEXT,
    mistakes    TEXT,
    FOREIGN KEY (exam_id) REFERENCES exams(exam_id)
);

INSERT OR IGNORE INTO exams (exam_name) VALUES ('CDS'), ('AFCAT'), ('CAPF'), ('CSE');

-- Queries used by the application (all via PreparedStatement)
-- INSERT : INSERT INTO test_records (...) VALUES ((SELECT exam_id FROM exams WHERE exam_name = ?), ?, ?, ?, ?, ?, ?, ?);
-- SELECT : SELECT ... FROM test_records t JOIN exams e ON t.exam_id = e.exam_id WHERE ... LIKE ? ORDER BY t.test_date DESC;
-- UPDATE : UPDATE test_records SET ... WHERE record_id = ?;
-- DELETE : DELETE FROM test_records WHERE record_id = ?;
-- SUMMARY: SELECT e.exam_name, t.subject, COUNT(*), AVG(t.marks), AVG(t.accuracy) FROM ... GROUP BY e.exam_name, t.subject;
