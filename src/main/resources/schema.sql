CREATE TABLE IF NOT EXISTS visit (
    install_id TEXT NOT NULL,
    visit_date TEXT NOT NULL,
    PRIMARY KEY (install_id, visit_date)
) WITHOUT ROWID;

CREATE INDEX IF NOT EXISTS visit_by_date ON visit (visit_date);
