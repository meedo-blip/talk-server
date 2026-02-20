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
        public String email;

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

        // 1. Find or create user
        User user = userService.findByEmail(request.email);

        if(user == null) {
            UserEntity newUser = new UserEntity();
            newUser.email = request.email;
            newUser.provider = request.provider;
            newUser.providerAccountId = request.providerId;
            user = new User(newUser);
            userService.save(user);
        }

        String token = jwtUtil.generateToken(user);

        return ResponseEntity.ok(Map.of("token", token,
                "expiresAt", System.currentTimeMillis() + (1000 * 60 * 60 * 24)));
    }
}
