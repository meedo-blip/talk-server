package me.abdulhamid.talk.controller;

import me.abdulhamid.talk.entity.ChatServerEntity;
import me.abdulhamid.talk.model.ChatServer;
import me.abdulhamid.talk.model.Message;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.service.ChatServerService;
import me.abdulhamid.talk.service.MessageService;
import me.abdulhamid.talk.service.UserChatServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequestMapping("/api/v1/")
public class ChatServerController {

    @Autowired
    private final ChatServerService chatServerService;
    @Autowired
    private final UserChatServerService userChatServerService;
    @Autowired
    private final MessageService messageService;

    public ChatServerController(ChatServerService chatServerService,
                                UserChatServerService userChatServerService,
                                MessageService messageService) {
        this.chatServerService = chatServerService;
        this.userChatServerService = userChatServerService;
        this.messageService = messageService;
    }

    @PostMapping("/chat-servers")
    public boolean saveChatServer(@RequestBody ChatServer chatServer,
                                  @AuthenticationPrincipal User user)  {
        if (user == null) {
            System.out.println("Error: User is null in saveChatServer");
            return false;
        }

        chatServer.ownerId = user.id;

        chatServerService.save(chatServer); // new id is generated for chat server

        System.out.println("Chat server saved with id: " + chatServer.id);
        return userChatServerService.linkUserToChatServer(user.id, chatServer.id);
    }

    @GetMapping("/chat-servers")
    public List<ChatServer> getAllChatServers(@AuthenticationPrincipal User user) {
        return userChatServerService.getChatServersForUser(user.id);
    }

    @GetMapping("/chat-servers/available")
    public List<ChatServer> getAvailableChatServers(@AuthenticationPrincipal User user) {
        return userChatServerService.getAvailableChatServersForUser(user.id);
    }

    @GetMapping("/chat-servers/{id}")
    public ResponseEntity<ChatServer> getById(@PathVariable("id") long id) {
        ChatServer chatServer = chatServerService.findById(id);
        return ResponseEntity.ok(chatServer);
    }

    @GetMapping("/chat-servers/{id}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable("id") long serverId,
                                                     @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(messageService.findByChatServerId(serverId));
    }

    @PostMapping("/chat-servers/{id}/join")
    public ResponseEntity<Map<String, Boolean>> joinChatServer(@PathVariable("id") long serverId,
                                                              @AuthenticationPrincipal User user) {
        if (user == null) {
            System.out.println("Error: User is null in joinChatServer");
            return ResponseEntity.badRequest().body(Map.of("joined", false));
        }
        
        System.out.println("User " + user.id + " is trying to join chat server with id: " + serverId);
        boolean success = userChatServerService.linkUserToChatServer(user.id, serverId);
        return ResponseEntity.ok(Map.of("joined", success));
    }

    @PutMapping("/chat-servers/{id}")
    public ResponseEntity<ChatServer> update(@PathVariable("id") long id,
                                           @RequestBody ChatServer chatServer,
                                             @AuthenticationPrincipal User user)
    {
        ChatServer server = chatServerService.findById(id);
        if(user.id != server.ownerId) {
            return ResponseEntity.ok(server);
        }
        chatServer.id = id;
        return ResponseEntity.ok(chatServerService.update(chatServer));
    }

}
