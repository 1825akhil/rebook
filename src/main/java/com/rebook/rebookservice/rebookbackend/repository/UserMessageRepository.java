package com.rebook.rebookservice.rebookbackend.repository;

import com.rebook.rebookservice.rebookbackend.domain.entity.UserMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserMessageRepository extends JpaRepository<UserMessage, Long> {

    List<UserMessage> findByReceiver_IdOrderBySentAtDesc(Long receiverId);

    @Query("""
            SELECT m
            FROM UserMessage m
            WHERE m.sender.id = :userId OR m.receiver.id = :userId
            ORDER BY m.sentAt DESC
            """)
    List<UserMessage> findAllByUserIdOrderBySentAtDesc(@Param("userId") Long userId);

    @Query("""
            SELECT m
            FROM UserMessage m
            WHERE (m.sender.id = :userOne AND m.receiver.id = :userTwo)
               OR (m.sender.id = :userTwo AND m.receiver.id = :userOne)
            ORDER BY m.sentAt ASC
            """)
    List<UserMessage> findConversation(@Param("userOne") Long userOne, @Param("userTwo") Long userTwo);

    long countByReceiver_IdAndSender_IdAndReadAtIsNull(Long receiverId, Long senderId);
}
