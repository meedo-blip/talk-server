package me.abdulhamid.talk.controller;

import me.abdulhamid.talk.config.JwtUtil;
import me.abdulhamid.talk.entity.UserEntity;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("api/v1/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserService userService;
    
    public static class SocialLoginRequest {
        public String provider;
        public String providerId;
        public String email; // Optional now

        public SocialLoginRequest() {
        }
    }
    
    public AuthController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }
    
    @PostMapping("/social")
    public ResponseEntity<?> socialLogin(@RequestBody SocialLoginRequest request) {

        System.out.println("\nSocial login request: " + request.provider + ", " + request.providerId + ", " + request.email + "\n");

        // 1. Find or create user by provider + providerAccountId (more reliable than email)
        User user = userService.findByProviderDetails(request.provider, request.providerId);

        if(user == null) {
            // New user - create with available info
            UserEntity newUser = new UserEntity();
            newUser.provider = request.provider;
            newUser.providerAccountId = request.providerId;
            newUser.email = request.email; // May be null for some providers
            user = userService.save(new User(newUser));
        } else {
            // Existing user - optionally update email if provided and different
            if (request.email != null && !request.email.equals(user.email)) {
                user.providerAccountId = request.providerId; // Ensure provider details are up to date
                user.provider = request.provider;
                user.email = request.email;
                user = userService.update(user);
            }
        }

        // Ensure user is not null before generating token
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to create or find user"));
        }

        String token = jwtUtil.generateToken(user);

        return ResponseEntity.ok(Map.of("token", token,
                "expiresAt", System.currentTimeMillis() + (1000 * 60 * 60 * 24)));
    }
}
