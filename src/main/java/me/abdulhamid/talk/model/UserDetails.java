package me.abdulhamid.talk.model;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import me.abdulhamid.talk.entity.UserDetailsEntity;
import java.util.ArrayList;
import java.util.List;

public class UserDetails {
    public long id;
    public String name;
    public String image;
    public List<Long> chatServerIds;


    public UserDetails(long id,  String name,  String image) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.chatServerIds = new ArrayList<>();
    }

    public UserDetails( String name, String image) {
        this.name = name;
        this.image = image;
        this.chatServerIds = new ArrayList<>();
    }

    public UserDetails(UserDetailsEntity entity) {
        if (entity != null) {
            this.id = entity.id;
            this.name = entity.name;
            this.image = entity.image;
            this.chatServerIds = entity.chatServerIds != null ? new ArrayList<>(entity.chatServerIds) : new ArrayList<>();
        }
    }

    public UserDetails() {
        this.chatServerIds = new ArrayList<>();
    }
}
