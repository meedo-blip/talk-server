package me.abdulhamid.talk.entity;

import jakarta.persistence.*;
import me.abdulhamid.talk.config.LongArrayConverter;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserDetails;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_details")
public class UserDetailsEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public long id;

        public String name;
        public String image;

        @OneToOne
        @JoinColumn(name = "user_id")
        public UserEntity user;

        @Convert(converter = LongArrayConverter.class)
        @Column(name = "chat_server_ids", columnDefinition = "text")
        public List<Long> chatServerIds = new ArrayList<>();

        public UserDetailsEntity(UserEntity user, UserDetails details) {
                if (user != null) {
                        this.user = user;
                }
                if (details != null) {
                        this.name = details.name;
                        this.image = details.image;
                }
        }
        public UserDetailsEntity() {
        }

}
