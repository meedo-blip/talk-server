package me.abdulhamid.talk.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public long id;

    public String provider;
    public String providerAccountId;
    public String name;
    public String email;
    public String image;

    public UserEntity(long id, String provider, String providerAccountId, String name, String email, String image) {
        this.id = id;
        this.provider = provider;
        this.providerAccountId = providerAccountId;
        this.name = name;
        this.email = email;
        this.image = image;
    }

    public UserEntity(String provider, String providerAccountId, String name, String email, String image) {
        this.provider = provider;
        this.providerAccountId = providerAccountId;
        this.name = name;
        this.email = email;
        this.image = image;

        System.out.println(image);
    }

    public UserEntity() {}
}
