package com.portfolio.repository;

import com.portfolio.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant,Long> {
    boolean existsByConversation_IdAndUser_Id(Long conversationId,Long userId);
    java.util.Optional<ConversationParticipant> findByConversation_IdAndUser_Id(Long conversationId,Long userId);
}
