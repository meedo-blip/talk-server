package me.abdulhamid.talk.model;

import me.abdulhamid.talk.entity.MessageEntity;

import java.sql.Timestamp;

public class Message {
    public long id;
    public long chatServerId;
    public long senderId;
    public User sender;
    public String content;
    public Timestamp createdAt;

    public Message() {
    }

    public Message(long chatServerId, long senderId, String content) {
        this.chatServerId = chatServerId;
        this.senderId = senderId;
        this.content = content;
    }

    public Message(long chatServerId, User sender, String content) {
        this.chatServerId = chatServerId;
        this.sender = sender;
        this.senderId = sender != null ? sender.id : 0;
        this.content = content;
    }

    public Message(long id, long chatServerId, long senderId, User sender, String content, Timestamp createdAt) {
        this.id = id;
        this.chatServerId = chatServerId;
        this.senderId = senderId;
        this.sender = sender;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Message(MessageEntity entity) {
        if (entity != null) {
            this.id = entity.id;
            this.chatServerId = entity.chatServerId;
            this.senderId = entity.senderId;
            this.content = entity.content;
            this.createdAt = entity.createdAt;
        }
    }
}
