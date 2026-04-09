# Array-Based User-ChatServer Relationship Usage Guide

## Overview
The user-chatserver relationship now uses PostgreSQL arrays instead of a junction table. This provides a cleaner, more direct way to access relationships.

## Data Structure

### In User Details
```java
UserDetailsEntity {
    long id;
    String name;
    String image;
    UserEntity user;
    List<Long> chatServerIds;  // New: Direct list of chat server IDs
}
```

### In Chat Server
```java
ChatServerEntity {
    Long id;
    String name;
    String description;
    String image;
    long ownerId;
    List<Long> userIds;  // New: Direct list of user IDs
}
```

## Common Operations

### 1. Add User to Chat Server
```java
userChatServerService.linkUserToChatServer(userId, chatServerId);
// This will:
// - Add chatServerId to user's chatServerIds array
// - Add userId to chat server's userIds array
```

### 2. Remove User from Chat Server
```java
userChatServerService.unlinkUserFromChatServer(userId, chatServerId);
// This will:
// - Remove chatServerId from user's chatServerIds array
// - Remove userId from chat server's userIds array
```

### 3. Get All Chat Servers for a User
```java
List<ChatServer> servers = userChatServerService.getChatServersForUser(userId);
// Returns list of ChatServer objects that user has access to
```

### 4. Get All Users in a Chat Server
```java
List<User> users = userChatServerService.getUsersForChatServer(serverId);
// Returns list of User objects that have access to this server
```

### 5. Check if User Has Access to Chat Server
```java
UserDetailsEntity details = userDetailsRepository.findByUserId(userId).orElse(null);
boolean hasAccess = details != null && details.chatServerIds.contains(chatServerId);
```

### 6. Get Available Chat Servers (not joined by user)
```java
List<ChatServer> available = userChatServerService.getAvailableChatServersForUser(userId);
// Returns chat servers that user is NOT currently in
```

## Database Queries (PostgreSQL)

### Find all chat servers for a user
```sql
SELECT id, name, description FROM chat_servers 
WHERE id = ANY(
  SELECT chat_server_ids FROM user_details WHERE user_id = ?
);
```

### Find all users in a chat server
```sql
SELECT id, email, provider FROM users 
WHERE id = ANY(
  SELECT user_ids FROM chat_servers WHERE id = ?
);
```

### Add user to chat server (direct SQL)
```sql
UPDATE chat_servers SET user_ids = array_append(user_ids, ?) WHERE id = ?;
UPDATE user_details SET chat_server_ids = array_append(chat_server_ids, ?) WHERE user_id = ?;
```

### Remove user from chat server (direct SQL)
```sql
UPDATE chat_servers SET user_ids = array_remove(user_ids, ?) WHERE id = ?;
UPDATE user_details SET chat_server_ids = array_remove(chat_server_ids, ?) WHERE user_id = ?;
```

## Model Serialization (JSON)

When serializing ChatServer or UserDetails to JSON:

```json
{
  "id": 1,
  "name": "General Chat",
  "userIds": [1, 2, 3],
  "ownerId": 1
}
```

```json
{
  "id": 1,
  "name": "John Doe",
  "image": "https://...",
  "chatServerIds": [1, 5, 7]
}
```

## WebSocket Integration

When sending WebSocket messages, the user arrays are now directly available:

```java
ChatServer server = chatServerService.findById(serverId);
List<Long> userIds = server.userIds;  // Direct access, no joins needed

// Send message to all users in server
userIds.forEach(userId -> {
    // Broadcast to user
});
```

## Performance Notes

✅ **Advantages:**
- Single column access for relationship data
- No join needed to get related IDs
- Arrays support fast containment checks
- Simpler query logic

⚠️ **Considerations:**
- Array size should be reasonable (PostgreSQL can handle large arrays)
- If you need to search within arrays frequently, consider indexing
- For very large user counts per server, monitor array sizes

## Migration from Junction Table

If migrating from the old `user_chat_server` table:

```sql
-- Migrate data
UPDATE chat_servers cs
SET user_ids = COALESCE(ARRAY_AGG(DISTINCT ucs.user_id), ARRAY[]::BIGINT[])
FROM user_chat_server ucs
WHERE ucs.chat_server_id = cs.id
GROUP BY cs.id;

UPDATE user_details ud
SET chat_server_ids = COALESCE(ARRAY_AGG(DISTINCT ucs.chat_server_id), ARRAY[]::BIGINT[])
FROM user_chat_server ucs
WHERE ucs.user_id = ud.user_id
GROUP BY ud.id;

-- Remove old table
DROP TABLE user_chat_server;
```

## Troubleshooting

### Arrays appear empty after operations
- Ensure you're calling `repository.save()` after modifying arrays
- Hibernate automatically tracks changes to `@ElementCollection` fields

### Type conversion issues
- Always use `Long.valueOf()` or wrap in Long when removing from lists
- Ensure IDs are BIGINT in database

### Performance issues with large arrays
- Consider adding GIN index: `CREATE INDEX idx_chat_servers_userids ON chat_servers USING GIN(user_ids);`
- Or GIST index: `CREATE INDEX idx_chat_servers_userids ON chat_servers USING GIST(user_ids);`

