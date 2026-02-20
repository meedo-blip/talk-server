package me.abdulhamid.talk.repository;

import me.abdulhamid.talk.entity.UserChatServerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserChatServerRepository extends JpaRepository<UserChatServerEntity, Long> {
}
