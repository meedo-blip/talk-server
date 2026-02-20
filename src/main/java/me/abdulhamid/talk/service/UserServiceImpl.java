package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.UserEntity;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.Arrays.stream;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public User save(User user) {
        UserEntity userEntity = new UserEntity(user.provider, user.providerAccountId, user.name, user.email, user.image);

//        if(userRepository.findAll().stream()
//                .anyMatch(u -> user.provider.equals(u.provider)
//                && user.providerAccountId.equals(u.providerAccountId))
//                || user.providerAccountId == null) {
//            System.out.println("User cant be added: " + user.provider + ", " + user.providerAccountId);
//            return null;
//        }

        if( user.email == null) {
            System.out.println("User email is null: " + user.provider + ", " + user.providerAccountId);
            return null;
        }

        if(userRepository.findAll().stream().anyMatch(u -> user.email.equals(u.email))) {
            System.out.println("User with email already exists: " + user.email);
            return null;
        }

        System.out.println("Saving user: " + user.provider + ", " + user.providerAccountId);
        userRepository.save(userEntity);
        return user;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll()
                .stream()
                .map(User::new)
                .toList();
    }

    @Override
    public boolean existsById(long id) {
        return userRepository.existsById(id);
    }

    @Override
    public User findById(long id) {
        return new User(userRepository.findById(id).orElse(null));
    }

    @Override
    public void deleteById(long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User update(User user) {
        UserEntity userEntity = new UserEntity(user.provider, user.providerAccountId, user.name, user.email, user.image);
        userEntity.id = user.id;
        userRepository.save(userEntity);
        return user;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findAll()
                .stream()
                .filter(u -> email.equals(u.email))
                .map(User::new)
                .findFirst()
                .orElse(null);
    }
}
