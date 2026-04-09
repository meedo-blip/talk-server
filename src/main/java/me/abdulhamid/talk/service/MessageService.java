package me.abdulhamid.talk.service;

import me.abdulhamid.talk.model.Message;

import java.util.List;

public interface MessageService {
    Message save(Message message);
    List<Message> findByChatServerId(long chatServerId);
}
