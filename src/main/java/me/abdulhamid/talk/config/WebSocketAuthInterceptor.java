package me.abdulhamid.talk.config;

import io.jsonwebtoken.lang.Objects;
import me.abdulhamid.talk.service.UserService;
import me.abdulhamid.talk.model.User;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    public WebSocketAuthInterceptor(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null) {
                throw new IllegalArgumentException("Missing Authorization header");
            }

            String token = authHeader.substring(7);

            if (!jwtUtil.validateToken(token)) {
                throw new IllegalArgumentException("Invalid JWT");
            }

            String userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            String providerAccountId = jwtUtil.extractProviderAccountId(token);
            String provider = jwtUtil.extractProvider(token);

            User user = null;
            if (userId != null && !userId.isBlank()) {
                user = userService.findById(Long.parseLong(userId));
            }
            if (user == null && email != null && !email.isBlank()) {
                user = userService.findByEmail(email);
            }
            if (user == null && provider != null && providerAccountId != null) {
                user = userService.findByProviderDetails(provider, providerAccountId);
            }

            System.out.println("WebSocket CONNECT with userId=" + userId + " email=" + email + " provider=" + provider + " providerAccountId=" + providerAccountId);

            if (user == null) {
                throw new IllegalArgumentException("WebSocket authentication failed: user not found");
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(user, null, List.of());

            accessor.setUser(authentication);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        return message;
    }
}