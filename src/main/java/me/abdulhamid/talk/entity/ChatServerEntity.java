package me.abdulhamid.talk.entity;

import jakarta.persistence.*;
import me.abdulhamid.talk.config.LongArrayConverter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chat_servers")
public class ChatServerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;
    public String description;
    public String image;
    
    @Column(name = "owner_id")
    public long ownerId;
    
    @Column(name = "is_private")
    public boolean isPrivate;

    @Convert(converter = LongArrayConverter.class)
    @Column(name = "user_ids", columnDefinition = "text")
    public List<Long> userIds = new ArrayList<>();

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
