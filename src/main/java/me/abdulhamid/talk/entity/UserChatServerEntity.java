package me.abdulhamid.talk.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_chat_server")
public class UserChatServerEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    public long id;

    public long userId;
    public long chatServerId;

    public UserChatServerEntity(long userId, long chatServerId) {
        this.userId = userId;
        this.chatServerId = chatServerId;
    }

    public UserChatServerEntity(long id, long userId, long chatServerId) {
        this.id = id;
        this.userId = userId;
        this.chatServerId = chatServerId;
    }

    public UserChatServerEntity() {}
}
