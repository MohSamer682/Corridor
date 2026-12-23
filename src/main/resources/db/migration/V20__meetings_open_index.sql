-- The meeting clock looks for open meetings every 30 seconds; without this it reads the whole table each time.
CREATE INDEX idx_meetings_open_ends_at ON meetings (ends_at, starts_at) WHERE status IN ('SCHEDULED', 'LIVE');
