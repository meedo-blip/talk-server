package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.ChatServerEntity;
import me.abdulhamid.talk.entity.UserChatServerEntity;
import me.abdulhamid.talk.entity.UserDetailsEntity;
import me.abdulhamid.talk.model.ChatServer;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserChatServer;
import me.abdulhamid.talk.repository.ChatServerRepository;
import me.abdulhamid.talk.repository.UserChatServerRepository;
import me.abdulhamid.talk.repository.UserDetailsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserChatServerServiceImpl implements UserChatServerService {

    private final UserService userService;
    private final ChatServerService chatServerService;
    private final UserChatServerRepository repository;
    private final UserDetailsRepository userDetailsRepository;
    private final ChatServerRepository chatServerRepository;


    public UserChatServerServiceImpl(UserChatServerRepository repository,
                                     UserService userService, ChatServerService chatServerService,
                                     UserDetailsRepository userDetailsRepository,
                                     ChatServerRepository chatServerRepository) {
        this.repository = repository;
        this.userService = userService;
        this.chatServerService = chatServerService;
        this.userDetailsRepository = userDetailsRepository;
        this.chatServerRepository = chatServerRepository;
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
    @Transactional
    public boolean linkUserToChatServer(long userId, long chatServerId) {
        // Get or create user details
        UserDetailsEntity userDetails = userDetailsRepository.findByUserId(userId).orElse(null);
        ChatServerEntity chatServer = chatServerRepository.findById(chatServerId).orElse(null);

        System.out.println("linkUserToChatServer: userId=" + userId + ", chatServerId=" + chatServerId);
        System.out.println("userDetails found: " + (userDetails != null));
        System.out.println("chatServer found: " + (chatServer != null));

        if (userDetails == null || chatServer == null) {
            System.out.println("linkUserToChatServer: returning false - userDetails or chatServer is null");
            return false;
        }

        // Check if user is already linked to chat server
        if (userDetails.chatServerIds.contains(chatServerId)) {
            System.out.println("User is already linked to chat server: " + userId + ", " + chatServerId);
            return false;
        }

        System.out.println("Before adding: userDetails.chatServerIds = " + userDetails.chatServerIds);
        System.out.println("Before adding: chatServer.userIds = " + chatServer.userIds);

        // Add chat server id to user details - Create NEW list to trigger converter
        java.util.List<Long> updatedServerIds = new java.util.ArrayList<>(userDetails.chatServerIds);
        updatedServerIds.add(chatServerId);
        userDetails.chatServerIds = updatedServerIds;
        userDetailsRepository.saveAndFlush(userDetails);

        userService.update(new User(userDetails.user)); // Update user to trigger any necessary updates

        // Add user id to chat server - Create NEW list to trigger converter
        if (!chatServer.userIds.contains(userId)) {
            java.util.List<Long> updatedUserIds = new java.util.ArrayList<>(chatServer.userIds);
            updatedUserIds.add(userId);
            chatServer.userIds = updatedUserIds;
            chatServerRepository.saveAndFlush(chatServer);
        }

        System.out.println("After adding: userDetails.chatServerIds = " + userDetails.chatServerIds);
        System.out.println("After adding: chatServer.userIds = " + chatServer.userIds);

        return true;
    }

    @Override
    @Transactional
    public boolean unlinkUserFromChatServer(long userId, long chatServerId) {
        // Get user details
        UserDetailsEntity userDetails = userDetailsRepository.findByUserId(userId).orElse(null);
        ChatServerEntity chatServer = chatServerRepository.findById(chatServerId).orElse(null);

        if (userDetails == null || chatServer == null) {
            return false;
        }

        // Remove chat server id from user details - Create NEW list to trigger converter
        java.util.List<Long> updatedServerIds = new java.util.ArrayList<>(userDetails.chatServerIds);
        updatedServerIds.remove(Long.valueOf(chatServerId));
        userDetails.chatServerIds = updatedServerIds;
        userDetailsRepository.saveAndFlush(userDetails);

        // Remove user id from chat server - Create NEW list to trigger converter
        java.util.List<Long> updatedUserIds = new java.util.ArrayList<>(chatServer.userIds);
        updatedUserIds.remove(Long.valueOf(userId));
        chatServer.userIds = updatedUserIds;
        chatServerRepository.saveAndFlush(chatServer);

        return true;
    }

    @Override
    @Transactional
    public void removeUser(long userId) {
        // Get all chat servers where user exists
        List<ChatServerEntity> chatServers = chatServerRepository.findAll().stream()
                .filter(cs -> cs.userIds.contains(userId))
                .toList();

        // Remove user from all chat servers
        for (ChatServerEntity chatServer : chatServers) {
            java.util.List<Long> updatedUserIds = new java.util.ArrayList<>(chatServer.userIds);
            updatedUserIds.remove(Long.valueOf(userId));
            chatServer.userIds = updatedUserIds;
            chatServerRepository.saveAndFlush(chatServer);
        }

        // Clear chat server ids from user details
        UserDetailsEntity userDetails = userDetailsRepository.findByUserId(userId).orElse(null);
        if (userDetails != null) {
            userDetails.chatServerIds = new java.util.ArrayList<>();
            userDetailsRepository.saveAndFlush(userDetails);
        }
    }

    @Override
    @Transactional
    public void removeChatServer(long chatServerId) {
        // Get all users who have this chat server
        List<UserDetailsEntity> userDetails = userDetailsRepository.findAll().stream()
                .filter(ud -> ud.chatServerIds.contains(chatServerId))
                .toList();

        // Remove chat server from all users
        for (UserDetailsEntity ud : userDetails) {
            java.util.List<Long> updatedServerIds = new java.util.ArrayList<>(ud.chatServerIds);
            updatedServerIds.remove(Long.valueOf(chatServerId));
            ud.chatServerIds = updatedServerIds;
            userDetailsRepository.saveAndFlush(ud);
        }

        // Clear user ids from chat server
        ChatServerEntity chatServer = chatServerRepository.findById(chatServerId).orElse(null);
        if (chatServer != null) {
            chatServer.userIds = new java.util.ArrayList<>();
            chatServerRepository.saveAndFlush(chatServer);
        }
    }

    @Override
    public List<ChatServer> getChatServersForUser(long userId) {
        UserDetailsEntity userDetails = userDetailsRepository.findByUserId(userId).orElse(null);
        if (userDetails == null || userDetails.chatServerIds == null || userDetails.chatServerIds.isEmpty()) {
            return List.of();
        }

        return userDetails.chatServerIds.stream()
                .map(chatServerService::findById)
                .toList();
    }

    @Override
    public List<User> getUsersForChatServer(long chatServerId) {
        ChatServerEntity chatServer = chatServerRepository.findById(chatServerId).orElse(null);
        if (chatServer == null || chatServer.userIds.isEmpty()) {
            return List.of();
        }

        return chatServer.userIds.stream()
                .map(userService::findById)
                .toList();
    }

    @Override
    public List<ChatServer> getAvailableChatServersForUser(long userId) {
        UserDetailsEntity userDetails = userDetailsRepository.findByUserId(userId).orElse(null);
        List<Long> userServerIds = userDetails != null ? userDetails.chatServerIds : List.of();

        return chatServerService.findAll().stream()
                .filter(server -> !userServerIds.contains(server.id))
                .toList();
    }
}
