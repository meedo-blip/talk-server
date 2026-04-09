package me.abdulhamid.talk.entity;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Entity
@Table(name = "messages")
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "chat_server_id", nullable = false)
    public Long chatServerId;

    @Column(name = "sender_id", nullable = false)
    public Long senderId;

    @Column(columnDefinition = "text", nullable = false)
    public String content;

    @Column(name = "created_at", nullable = false)
    public Timestamp createdAt = new Timestamp(System.currentTimeMillis());

    public MessageEntity() {
    }

    public MessageEntity(Long chatServerId, Long senderId, String content) {
        this.chatServerId = chatServerId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }
}
