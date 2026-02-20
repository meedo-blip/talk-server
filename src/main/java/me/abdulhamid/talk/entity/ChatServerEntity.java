package me.abdulhamid.talk.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_servers")
public class ChatServerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;
    public String description;
    public String image;
    public long ownerId;

    public ChatServerEntity(long id, String name, String description, String image, long ownerId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.ownerId = ownerId;
    }

    public ChatServerEntity(String name, String description, String image, long ownerId) {
        this.name = name;
        this.description = description;
        this.image = image;
        this.ownerId = ownerId;
    }

    public ChatServerEntity() {}
}
