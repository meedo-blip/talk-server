package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.ChatServerEntity;
import me.abdulhamid.talk.model.ChatServer;

import java.util.List;

public interface ChatServerService {
    ChatServer save(ChatServer chatServer);

    List<ChatServer> findAll();

    boolean existsById(long id);

    ChatServer findById(long id);

    void deleteById(long id);

    ChatServer update(ChatServer chatServer);
}
