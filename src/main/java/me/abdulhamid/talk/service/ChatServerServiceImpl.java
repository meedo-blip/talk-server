package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.ChatServerEntity;
import me.abdulhamid.talk.model.ChatServer;
import me.abdulhamid.talk.repository.ChatServerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.Arrays.stream;

@Service
public class ChatServerServiceImpl implements ChatServerService{

    private final ChatServerRepository repository;

    public ChatServerServiceImpl(ChatServerRepository repository) {
        this.repository = repository;
    }

    @Override
    public ChatServer save(ChatServer chatServer) {
        ChatServerEntity ent = repository.save(new ChatServerEntity(chatServer.name, chatServer.description, chatServer.image, chatServer.ownerId));
        chatServer.id = ent.id;
        System.out.println("Saved chat server: " + chatServer.name + ", id: " + chatServer.id);
        return chatServer;
    }

    @Override
    public List<ChatServer> findAll() {
        return repository.findAll()
                .stream()
                .map(ChatServer::new)
                .toList();
    }

    @Override
    public boolean existsById(long id) {
        return repository.existsById(id);
    }

    @Override
    public ChatServer findById(long id) {
        return new ChatServer(repository.findById(id).orElse(null));
    }

    @Override
    public void deleteById(long id) {
        repository.deleteById(id);
    }

    @Override
    public ChatServer update(ChatServer chatServer) {
        return null;
    }
}
