package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.UserChatServerEntity;
import me.abdulhamid.talk.model.ChatServer;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserChatServer;
import me.abdulhamid.talk.repository.UserChatServerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserChatServerServiceImpl implements UserChatServerService {

    private final UserService userService;
    private final ChatServerService chatServerService;

    private final UserChatServerRepository repository;


    public UserChatServerServiceImpl(UserChatServerRepository repository,
                                     UserService userService, ChatServerService chatServerService) {
        this.repository = repository;
        this.userService = userService;
        this.chatServerService = chatServerService;
    }

    @Override
    public UserChatServer save(UserChatServer userChatServer) {
        repository.save(new UserChatServerEntity(userChatServer.userId, userChatServer.chatServerId));
        return userChatServer;
    }

    @Override
    public List<UserChatServer> findAll() {
        return repository.findAll()
                .stream()
                .map(UserChatServer::new)
                .toList();
    }

    @Override
    public UserChatServer findById(long id) {
        return new UserChatServer(repository.findById(id).orElse(null));
    }

    @Override
    public void deleteById(long id) {
        repository.deleteById(id);
    }

    @Override
    public UserChatServer update(UserChatServer userChatServer) {
        return null;
    }

    @Override
    public boolean linkUserToChatServer(long userId, long chatServerId) {
        //if(!userService.existsById(userId) || !chatServerService.existsById(chatServerId))
            //return false;

        if(repository.findAll().stream()
                .anyMatch(ucs -> ucs.userId == userId && ucs.chatServerId == chatServerId)) {
            System.out.println("User is already linked to chat server: " + userId + ", " + chatServerId);
            return false;
        }

        repository.save(new UserChatServerEntity(userId, chatServerId));
        return true;
    }

    @Override
    public boolean unlinkUserFromChatServer(long userId, long chatServerId) {

        repository.findAll().stream()
                .filter(ucs -> ucs.userId == userId && ucs.chatServerId == chatServerId)
                .forEach(ucs -> repository.deleteById(ucs.id));
        return true;
    }

    @Override
    public void removeUser(long userId) {
            repository.findAll().stream()
                    .filter(ucs -> ucs.userId == userId)
                    .forEach(ucs -> repository.deleteById(ucs.id));
    }

    @Override
    public void removeChatServer(long chatServerId) {
        repository.findAll().stream()
                .filter(ucs -> ucs.chatServerId == chatServerId)
                .forEach(ucs -> repository.deleteById(ucs.id));
    }

    @Override
    public List<ChatServer> getChatServersForUser(long userId) {
        return repository.findAll().stream()
                .filter(ucs -> ucs.userId == userId)
                .map(ucs -> chatServerService.findById(ucs.chatServerId))
                .toList();
    }

    @Override
    public List<User> getUsersForChatServer(long chatServerId) {
        return repository.findAll().stream()
                .filter(ucs -> ucs.chatServerId == chatServerId)
                .map(ucs -> userService.findById(ucs.userId))
                .toList();
    }
}
