package me.abdulhamid.talk.model;

import me.abdulhamid.talk.entity.UserChatServerEntity;

public class UserChatServer {
    public long id;
    public long userId;
    public long chatServerId;

    public UserChatServer(long id, long userId, long chatServerId) {
        this.id = id;
        this.userId = userId;
        this.chatServerId = chatServerId;
    }

    public UserChatServer(UserChatServerEntity entity) {
        if (entity != null) {
            this.id = entity.id;
            this.userId = entity.userId;
            this.chatServerId = entity.chatServerId;
        }
    }

    public UserChatServer() { }
}
