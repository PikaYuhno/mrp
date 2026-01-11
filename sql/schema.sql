CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";


CREATE TABLE IF NOT EXISTS users (
username TEXT PRIMARY KEY,
password_hash TEXT NOT NULL,
email TEXT,
display_name TEXT
);


CREATE TABLE IF NOT EXISTS media (
id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
title TEXT NOT NULL,
description TEXT,
media_type TEXT NOT NULL,
release_year INT NOT NULL,
genres TEXT[] NOT NULL DEFAULT '{}',
age_restriction INT NOT NULL,
creator_username TEXT NOT NULL REFERENCES users(username),
average_score NUMERIC(3,2)
);


CREATE TABLE IF NOT EXISTS ratings (
id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
media_id UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
username TEXT NOT NULL REFERENCES users(username),
stars INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
comment TEXT,
confirmed BOOLEAN NOT NULL DEFAULT FALSE,
timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
UNIQUE(media_id, username)
);


CREATE TABLE IF NOT EXISTS rating_likes (
rating_id UUID NOT NULL REFERENCES ratings(id) ON DELETE CASCADE,
username TEXT NOT NULL REFERENCES users(username),
PRIMARY KEY (rating_id, username)
);


CREATE TABLE IF NOT EXISTS favorites (
username TEXT NOT NULL REFERENCES users(username),
media_id UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
PRIMARY KEY (username, media_id)
);