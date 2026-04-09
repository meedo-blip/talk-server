package me.abdulhamid.talk.controller;

import me.abdulhamid.talk.model.Message;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.service.MessageService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ChatController {

    public static class ChatMessage {
        public Long id;
        public Long serverId;
        public String content;
        public User sender;
        public java.sql.Timestamp createdAt;
    }

    private final List<ChatMessage> messages = new ArrayList<>();
    private final MessageService messageService;

    public ChatController(MessageService messageService) {
        this.messageService = messageService;
    }

    @MessageMapping("/chat.send/{serverId}")
    @SendTo("/topic/server/{serverId}")
    public ChatMessage sendMessage(
            @DestinationVariable Long serverId,
            ChatMessage message,
            @AuthenticationPrincipal UsernamePasswordAuthenticationToken auth
            ) {

        User authUser = (User) auth.getPrincipal();
        if (authUser == null) {
            throw new IllegalArgumentException("Authenticated user is required to send messages");
        }

        message.sender = authUser;

        Message savedMessage = messageService.save(new Message(serverId, authUser, message.content));

        ChatMessage response = new ChatMessage();
        response.id = savedMessage.id;
        response.serverId = savedMessage.chatServerId;
        response.content = savedMessage.content;
        response.createdAt = savedMessage.createdAt;
        response.sender = savedMessage.sender;

        System.out.println("Received message for server " + serverId + " from user " + response.sender.email + ": " + response.content);
        messages.add(response);
        return response;
    }
}