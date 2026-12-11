CREATE TABLE accommodation
(
    id          SERIAL PRIMARY KEY,
    type        VARCHAR(32),
    bed_type    VARCHAR(32),
    max_guests  INT,
    description VARCHAR(512)
);

CREATE TABLE room_fair
(
    id     SERIAL PRIMARY KEY,
    value  DOUBLE PRECISION,
    season VARCHAR(32)
);

CREATE TABLE accommodation_room_fair_relation
(
    id               SERIAL PRIMARY KEY,
    accommodation_id INT REFERENCES accommodation (id),
    room_fair_id     INT REFERENCES room_fair (id)
);