CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY,
    provider TEXT NOT NULL,
    providerAccountId TEXT NOT NULL,
    email TEXT, -- Made nullable since we now use provider+providerAccountId as primary identifier
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE(provider, providerAccountId) -- Ensure unique users per provider
);

CREATE TABLE IF NOT EXISTS user_details (
    id BIGINT PRIMARY KEY,
    user_id BIGINT UNIQUE,
    name TEXT,
    image TEXT,
    chat_server_ids TEXT DEFAULT '{}',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE roles (
    id PRIMARY KEY,
    name TEXT UNIQUE NOT NULL
);

CREATE TABLE user_roles (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_servers (
    id BIGSERIAL PRIMARY KEY,
    name TEXT,
    description TEXT,
    image TEXT,
    owner_id BIGINT,
    is_private BOOLEAN NOT NULL DEFAULT FALSE,
    user_ids TEXT DEFAULT '{}',
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS messages (
    id BIGSERIAL PRIMARY KEY,
    chat_server_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (chat_server_id) REFERENCES chat_servers(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_messages_chat_server_created_at ON messages(chat_server_id, created_at);
