CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_events_starts_at_id
    ON seatflow.events (starts_at, id);

CREATE INDEX idx_venues_lower_city
    ON seatflow.venues (lower(city));

-- Поиск по подстроке LIKE '%...%' не использует обычный B-tree по названию.
CREATE INDEX idx_events_lower_title_trgm
    ON seatflow.events USING gin (lower(title) gin_trgm_ops);
