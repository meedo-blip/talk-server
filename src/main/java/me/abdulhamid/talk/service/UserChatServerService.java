package me.abdulhamid.talk.service;

import me.abdulhamid.talk.model.ChatServer;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserChatServer;

import java.util.List;

public interface UserChatServerService {
    UserChatServer save(UserChatServer UserChatServer);

    List<UserChatServer> findAll();

    UserChatServer findById(long id);

    void deleteById(long id);

    UserChatServer update(UserChatServer userChatServer);

    boolean linkUserToChatServer(long userId, long chatServerId);

    boolean unlinkUserFromChatServer(long userId, long chatServerId);

    void removeUser(long userId);

    void removeChatServer(long chatServerId);

    List<ChatServer> getChatServersForUser(long userId);

    List<User> getUsersForChatServer(long chatServerId);

    List<ChatServer> getAvailableChatServersForUser(long userId);
}
