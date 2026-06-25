package com.wellcalm.core.service;

import com.wellcalm.common.entity.Patient;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.core.dto.ChatMessageDTO;
import com.wellcalm.core.dto.ConversationDTO;
import com.wellcalm.core.entity.ChatMessage;
import com.wellcalm.core.repository.ChatMessageRepository;
import com.wellcalm.core.repository.ExpertRepository;
import com.wellcalm.core.repository.PatientAssignedExpertRepository;
import com.wellcalm.core.repository.PatientRepository;
import com.wellcalm.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final PatientRepository patientRepository;
    private final ExpertRepository expertRepository;
    private final PatientAssignedExpertRepository patientAssignedExpertRepository;
    private final UserRepository userRepository;

    /**
     * Validates that patient and expert are assigned to each other.
     * Uses User IDs (from JWT) and resolves to profile IDs for the check.
     */
    public void validateChatAccess(Long patientUserId, Long expertUserId) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Erişim reddedildi"));

        Expert expert = expertRepository.findByUserId(expertUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Erişim reddedildi"));

        boolean assigned = patientAssignedExpertRepository.existsByPatientIdAndExpertId(
                patient.getId(), expert.getId());

        if (!assigned) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Bu uzmanla mesajlaşma yetkiniz bulunmuyor");
        }
    }

    @Transactional
    public ChatMessageDTO saveMessage(Long patientUserId, Long expertUserId,
                                       Long senderId, UserRole senderRole, String content) {
        validateChatAccess(patientUserId, expertUserId);

        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesaj boş olamaz");
        }
        if (content.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesaj 2000 karakterden uzun olamaz");
        }

        ChatMessage message = new ChatMessage();
        message.setPatientUserId(patientUserId);
        message.setExpertUserId(expertUserId);
        message.setSenderId(senderId);
        message.setSenderRole(senderRole);
        message.setContent(content.trim());
        message = chatMessageRepository.save(message);

        return toDTO(message);
    }

    public Page<ChatMessageDTO> getMessages(Long patientUserId, Long expertUserId, Pageable pageable) {
        return chatMessageRepository
                .findByPatientUserIdAndExpertUserIdOrderBySentAtDesc(patientUserId, expertUserId, pageable)
                .map(this::toDTO);
    }

    public List<ConversationDTO> getConversations(Long userId, UserRole role) {
        if (role == UserRole.PATIENT) {
            return getPatientConversations(userId);
        } else {
            return getExpertConversations(userId);
        }
    }

    @Transactional
    public void markAsRead(Long patientUserId, Long expertUserId, Long readerId) {
        chatMessageRepository.markMessagesAsRead(patientUserId, expertUserId, readerId);
    }

    private List<ConversationDTO> getPatientConversations(Long patientUserId) {
        List<Long> expertUserIds = chatMessageRepository.findDistinctExpertUserIdsByPatientUserId(patientUserId);
        return expertUserIds.stream()
                .map(expertUserId -> buildConversation(patientUserId, expertUserId, true))
                .collect(Collectors.toList());
    }

    private List<ConversationDTO> getExpertConversations(Long expertUserId) {
        List<Long> patientUserIds = chatMessageRepository.findDistinctPatientUserIdsByExpertUserId(expertUserId);
        return patientUserIds.stream()
                .map(patientUserId -> buildConversation(patientUserId, expertUserId, false))
                .collect(Collectors.toList());
    }

    private ConversationDTO buildConversation(Long patientUserId, Long expertUserId, boolean viewerIsPatient) {
        Long partnerId = viewerIsPatient ? expertUserId : patientUserId;
        User partner = userRepository.findById(partnerId).orElse(null);
        String partnerName = partner != null ? partner.getFullName() : "Bilinmiyor";
        String partnerRole = partner != null ? partner.getRole().name() : "";

        java.util.Optional<ChatMessage> latest = chatMessageRepository
                .findLatestMessage(patientUserId, expertUserId);
        String lastMsg = latest.map(ChatMessage::getContent).orElse("");
        java.time.LocalDateTime lastMsgAt = latest.map(ChatMessage::getSentAt).orElse(null);

        Long viewerId = viewerIsPatient ? patientUserId : expertUserId;
        long unread = chatMessageRepository
                .countByPatientUserIdAndExpertUserIdAndReadAtIsNullAndSenderIdNot(
                        patientUserId, expertUserId, viewerId);

        return new ConversationDTO(partnerId, partnerName, partnerRole,
                lastMsg, lastMsgAt, unread);
    }

    private ChatMessageDTO toDTO(ChatMessage m) {
        return new ChatMessageDTO(m.getId(), m.getPatientUserId(), m.getExpertUserId(),
                m.getSenderId(), m.getSenderRole(), m.getContent(), m.getSentAt(), m.getReadAt());
    }
}
