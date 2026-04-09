package me.abdulhamid.talk.entity;

import jakarta.persistence.*;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserDetails;

import java.sql.Timestamp;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public long id;

    public String provider;
    public String providerAccountId;
    public String email;

    @Column(nullable = false)
    public boolean enabled = true;

    public Timestamp createdAt = new Timestamp(System.currentTimeMillis());

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    public UserDetailsEntity details;

    public UserEntity (User user) {
        if (user != null) {
            this.provider = user.provider;
            this.providerAccountId = user.providerAccountId;
            this.email = user.email;
            this.createdAt = user.createdAt;
            this.enabled = user.enabled;
            if (user.details != null) {
                this.details = new UserDetailsEntity(this, user.details);
            }
        }
    }

    public UserEntity() {}
}
