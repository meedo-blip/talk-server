package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.MessageEntity;
import me.abdulhamid.talk.model.Message;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository repository;
    private final UserService userService;

    public MessageServiceImpl(MessageRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Override
    public Message save(Message message) {
        if (message == null) {
            return null;
        }
        if (message.sender == null && message.senderId == 0) {
            throw new IllegalArgumentException("Message must include a sender");
        }

        long senderId = message.sender != null ? message.sender.id : message.senderId;
        MessageEntity entity = new MessageEntity(message.chatServerId, senderId, message.content);
        MessageEntity saved = repository.save(entity);

        User sender = message.sender != null ? message.sender : userService.findById(saved.senderId);
        return new Message(saved.id, saved.chatServerId, saved.senderId, sender, saved.content, saved.createdAt);
    }

    @Override
    public List<Message> findByChatServerId(long chatServerId) {
        return repository.findByChatServerIdOrderByCreatedAtAsc(chatServerId)
                .stream()
                .map(entity -> {
                    Message message = new Message(entity);
                    message.sender = userService.findById(entity.senderId);
                    return message;
                })
                .collect(Collectors.toList());
    }
}
