package me.abdulhamid.talk.model;

import me.abdulhamid.talk.entity.UserEntity;

import java.security.Principal;

public class User implements Principal {

    public long id;
    public String provider;
    public String providerAccountId;
    public String name;
    public String email;
    public String image;

    public User(long id,
                String provider, String providerAccountId,
                String name, String email, String image) {
        this.id = id;
        this.provider = provider;
        this.name = name;
        this.email = email;
        this.image = image;
    }

    public User(UserEntity userEntity) {
        if (userEntity != null) {
            this.id = userEntity.id;
            this.provider = userEntity.provider;
            this.name = userEntity.name;
            this.email = userEntity.email;
            this.image = userEntity.image;
        }
    }

    public User() {}

    @Override
    public String getName() {
        return name;
    }
}
