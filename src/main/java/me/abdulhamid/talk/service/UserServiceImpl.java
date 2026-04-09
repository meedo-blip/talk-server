package me.abdulhamid.talk.service;

import me.abdulhamid.talk.entity.UserDetailsEntity;
import me.abdulhamid.talk.entity.UserEntity;
import me.abdulhamid.talk.model.User;
import me.abdulhamid.talk.model.UserDetails;
import me.abdulhamid.talk.repository.UserDetailsRepository;
import me.abdulhamid.talk.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static java.util.Arrays.stream;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDetailsRepository userDetailsRepository;

    public UserServiceImpl(UserRepository userRepository, UserDetailsRepository userDetailsRepository) {
        this.userDetailsRepository = userDetailsRepository;
        this.userRepository = userRepository;
    }


    @Override
    public User save(User user) {
        UserEntity userEntity = new UserEntity(user);

        // Check if user already exists by provider + providerAccountId
        Optional<UserEntity> existingByProvider = userRepository.findAll().stream()
                .filter(u -> user.provider.equals(u.provider)
                && user.providerAccountId.equals(u.providerAccountId))
                .findFirst();
        
        if(existingByProvider.isPresent()) {
            System.out.println("User already exists: " + user.provider + ", " + user.providerAccountId);
            return new User(existingByProvider.get());
        }

        // Allow users without email (for OAuth providers that don't provide it)
        // But if email is provided, check for duplicates
        if(user.email != null && userRepository.findAll().stream()
                .anyMatch(u -> Objects.equals(user.email, u.email))) {
            System.out.println("User with email already exists: " + user.email);
            // Find and return the existing user with this email
            Optional<UserEntity> existingByEmail = userRepository.findAll().stream()
                    .filter(u -> Objects.equals(user.email, u.email))
                    .findFirst();
            return existingByEmail.map(User::new).orElse(null);
        }

        System.out.println("Saving user: " + user.provider + ", " + user.providerAccountId + ", email: " + user.email);
        UserEntity savedEntity = userRepository.save(userEntity);
        
        // Ensure user details exist
        if (savedEntity.details == null) {
            UserDetailsEntity userDetails = new UserDetailsEntity();
            userDetails.user = savedEntity;
            userDetails.name = user.details != null ? user.details.name : null;
            userDetails.image = user.details != null ? user.details.image : null;
            userDetails.chatServerIds = user.details != null ? new ArrayList<>(user.details.chatServerIds) : new ArrayList<>();
            userDetailsRepository.save(userDetails);
            savedEntity.details = userDetails;
        } else {
            userDetailsRepository.save(savedEntity.details);
        }
        
        return new User(savedEntity);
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
    @Transactional(readOnly = true)
    public User findById(long id) {
        return new User(userRepository.findById(id).orElse(null));
    }

    @Override
    public void deleteById(long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User update(User user) {
        // Update user basic info only
        UserEntity existingUser = userRepository.findById(user.id).orElse(null);
        if (existingUser != null) {
            existingUser.email = user.email;
            existingUser.provider = user.provider;
            existingUser.providerAccountId = user.providerAccountId;
            if(user.details != null) {
                if (existingUser.details == null) {
                    existingUser.details = new UserDetailsEntity();
                    existingUser.details.user = existingUser;
                }
                existingUser.details.name = user.details.name;
                existingUser.details.image = user.details.image;
                existingUser.details.chatServerIds = user.details.chatServerIds != null ? new ArrayList<>(user.details.chatServerIds) : new ArrayList<>();
            }
            userRepository.save(existingUser);
            userDetailsRepository.save(existingUser.details);
        }
        
        // Handle user details separately - only update if they exist
//        if (user.details != null) {
//            UserDetailsEntity existingDetails = userDetailsRepository.findByUserId(user.id).orElse(null);
//            if (existingDetails != null) {
//                // Update existing details
//                existingDetails.name = user.details.name;
//                existingDetails.image = user.details.image;
//                userDetailsRepository.save(existingDetails);
//            } else {
//                // User details should exist, but if not, create them
//                System.out.println("Warning: User details not found for user " + user.id + ", creating new ones");
//                UserDetailsEntity newDetails = new UserDetailsEntity();
//                newDetails.user = existingUser;
//                newDetails.name = user.details.name;
//                newDetails.image = user.details.image;
//                newDetails.chatServerIds = user.details.chatServerIds != null ? new ArrayList<>(user.details.chatServerIds) : new ArrayList<>();
//                userDetailsRepository.save(newDetails);
//            }
//        }

        return user;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findAll()
                .stream()
                .filter(u -> Objects.equals(u.email, email))
                .map(User::new)
                .findFirst()
                .orElse(null);
    }

    @Override
    public User findByProviderDetails(String provider, String providerAccountId) {
        Optional<UserEntity> userEntity = userRepository.findByProviderAndProviderAccountId(provider, providerAccountId);
        return userEntity.map(User::new).orElse(null);
    }
}
