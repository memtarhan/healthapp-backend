package com.wellcalm.core.repository;

import com.wellcalm.core.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findByPatientUserIdAndExpertUserIdOrderBySentAtDesc(
            Long patientUserId, Long expertUserId, Pageable pageable);

    @Query("SELECT DISTINCT m.expertUserId FROM ChatMessage m WHERE m.patientUserId = :userId")
    List<Long> findDistinctExpertUserIdsByPatientUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT m.patientUserId FROM ChatMessage m WHERE m.expertUserId = :userId")
    List<Long> findDistinctPatientUserIdsByExpertUserId(@Param("userId") Long userId);

    @Query(value = "SELECT * FROM chat_messages WHERE patient_user_id = :patientUserId AND expert_user_id = :expertUserId ORDER BY sent_at DESC LIMIT 1",
           nativeQuery = true)
    java.util.Optional<ChatMessage> findLatestMessage(@Param("patientUserId") Long patientUserId,
                                                       @Param("expertUserId") Long expertUserId);

    long countByPatientUserIdAndExpertUserIdAndReadAtIsNullAndSenderIdNot(
            Long patientUserId, Long expertUserId, Long readerId);

    @Modifying
    @Query("UPDATE ChatMessage m SET m.readAt = CURRENT_TIMESTAMP WHERE m.patientUserId = :patientUserId AND m.expertUserId = :expertUserId AND m.senderId != :readerId AND m.readAt IS NULL")
    void markMessagesAsRead(@Param("patientUserId") Long patientUserId,
                            @Param("expertUserId") Long expertUserId,
                            @Param("readerId") Long readerId);
}
