package me.abdulhamid.talk.controller;

import me.abdulhamid.talk.model.User;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ChatController {

    public static class ChatMessage {
        public Long serverId;
        public String content;
        public User sender;
    }

    private final List<ChatMessage> messages = new ArrayList();

    @MessageMapping("/chat.send/{serverId}")
    @SendTo("/topic/server/{serverId}")
    public ChatMessage sendMessage(
            @DestinationVariable Long serverId,
            ChatMessage message,
            Principal principal
    ) {
        User authUser =  (User) ((Authentication) principal).getPrincipal();

        System.out.println("Received message for server " + serverId + ": " + message.content);
        System.out.println("Auth user: " + authUser.getName()  + ", " + authUser.email + ", " + authUser.name + ", " + authUser.provider + ", " + authUser.providerAccountId + "\n");

        message.sender = authUser;
        messages.add(message);
        return message;
    }
}