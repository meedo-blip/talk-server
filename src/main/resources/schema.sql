CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY,
    provider VARCHAR(255),
    providerAccountId VARCHAR(255),
    name VARCHAR(255),
    email VARCHAR(255),
    image VARCHAR(1024)
);

CREATE TABLE IF NOT EXISTS chat_servers (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255),
    image VARCHAR(1024),
    owner_id BIGINT
);

CREATE TABLE IF NOT EXISTS user_chat_server (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    chat_server_id BIGINT,
);

