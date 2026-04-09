package me.abdulhamid.talk.controller;

import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static java.rmi.server.LogStream.log;

@RestController
@RequestMapping("/api/v1/")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    @Autowired
    public static UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/users")
    public ResponseEntity<User> updateUser(
            @RequestBody User user,
            @AuthenticationPrincipal User authUser
    )
    {
        System.out.println("Update user request: " + user.id + ", " + user.email);
        if(authUser == null) return ResponseEntity.ok(null);

        System.out.println("Auth user: " + authUser.email);

        //if(!Objects.equals(authUser.email, "hamidalramzy8@gmail.com"))
            user.id = authUser.id;

        return ResponseEntity.ok(userService.update(user));
    }



    //@PostMapping("/users")
    public User saveUser(@RequestBody User user,
                         @AuthenticationPrincipal User authUser) {
        if(authUser == null) return null;
        System.out.println("Auth user: " + authUser.email);
        user.email = authUser.email;
        return userService.save(user);
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.findAll();
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteUserById(
            @PathVariable("id") long id) {
        User user = userService.findById(id);
        if(user == null) {
            Map<String, Boolean> response = Map.of("deleted", Boolean.FALSE);
            return ResponseEntity.ok(response);
        }
        user.enabled = false;
        userService.update(user);
        Map<String, Boolean> response = Map.of("deleted", Boolean.TRUE);
        return ResponseEntity.ok(response);
    }

}
