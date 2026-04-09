package me.abdulhamid.talk.repository;

import me.abdulhamid.talk.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Long> {
    List<MessageEntity> findByChatServerIdOrderByCreatedAtAsc(Long chatServerId);
}
