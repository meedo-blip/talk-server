package me.abdulhamid.talk.service;

import me.abdulhamid.talk.model.User;

import java.util.List;

public interface UserService {
    User save(User user);

    List<User> findAll();

    boolean existsById(long id);

    User findById(long id);

    void deleteById(long id);

    User update(User user);

    User findByEmail(String email);

    User findByProviderDetails(String provider, String providerAccountId);
}
