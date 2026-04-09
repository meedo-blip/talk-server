package me.abdulhamid.talk.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToOne;
import me.abdulhamid.talk.entity.UserEntity;
import me.abdulhamid.talk.model.UserDetails;

import java.security.Principal;
import java.sql.Timestamp;

public class User implements Principal {

    public long id;
    public String provider;
    public String providerAccountId;
    public String email;
    public UserDetails details;
    public boolean enabled;
    public Timestamp createdAt;

    public User(long id,
                String provider, String providerAccountId,
                String email, boolean enabled, Timestamp createdAt) {
        this.id = id;
        this.provider = provider;
        this.email = email;
        this.providerAccountId = providerAccountId;
        this.enabled = enabled;
        this.createdAt = createdAt;
    }

    public User(UserEntity userEntity) {
        if (userEntity != null) {
            this.id = userEntity.id;
            this.provider = userEntity.provider;
            this.email = userEntity.email;
            this.details = new UserDetails(userEntity.details);
            this.providerAccountId = userEntity.providerAccountId;
            this.enabled = userEntity.enabled;
            this.createdAt = userEntity.createdAt;
        }
    }

    public User() {}

    @Override
    public String getName() {
        return email != null ? email : "user-" + id;
    }
}
