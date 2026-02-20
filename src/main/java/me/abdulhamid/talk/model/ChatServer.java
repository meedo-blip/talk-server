package me.abdulhamid.talk.model;

import me.abdulhamid.talk.entity.ChatServerEntity;

public class ChatServer {
        public long id;
        public String name;
        public String description;
        public String image;
        public long ownerId;

        public ChatServer(long id, String name, String description, String image, long ownerId) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.image = image;
            this.ownerId = ownerId;
        }

        public ChatServer(ChatServerEntity entity) {
                if(entity != null) {
                    this.id = entity.id;
                    this.name = entity.name;
                    this.description = entity.description;
                    this.image = entity.image;
                    this.ownerId = entity.ownerId;
                }
        }
        public ChatServer() {}
}
