package me.abdulhamid.talk.repository;

import me.abdulhamid.talk.entity.ChatServerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatServerRepository extends JpaRepository<ChatServerEntity, Long> {
}
