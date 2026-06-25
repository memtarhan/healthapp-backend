package com.wellcalm.core.service;

import com.wellcalm.common.dto.UserSessionCreditDTO;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.core.repository.UserRepository;
import com.wellcalm.core.repository.UserSessionCreditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for user credit-related operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserCreditService {

    private final UserRepository userRepository;
    private final UserSessionCreditRepository userSessionCreditRepository;

    /**
     * Get user's session credits by email
     */
    public UserSessionCreditDTO getUserCredits(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        UserSessionCredit credit = userSessionCreditRepository.findByUserId(user.getId())
                .orElse(createDefaultCredit(user));

        return toDTO(credit);
    }

    private UserSessionCredit createDefaultCredit(User user) {
        UserSessionCredit credit = new UserSessionCredit();
        credit.setUser(user);
        credit.setClinicalPsychologistSessions(0);
        credit.setPsychologicalCounselorSessions(0);
        credit.setDietitianSessions(0);
        credit.setPhysiotherapistSessions(0);
        credit.setTotalSessionsPurchased(0);
        credit.setTotalSessionsUsed(0);
        return credit;
    }

    private UserSessionCreditDTO toDTO(UserSessionCredit credit) {
        UserSessionCreditDTO dto = new UserSessionCreditDTO();
        dto.setId(credit.getId());
        dto.setUserId(credit.getUser().getId());
        dto.setClinicalPsychologistSessions(credit.getClinicalPsychologistSessions());
        dto.setPsychologicalCounselorSessions(credit.getPsychologicalCounselorSessions());
        dto.setDietitianSessions(credit.getDietitianSessions());
        dto.setPhysiotherapistSessions(credit.getPhysiotherapistSessions());
        dto.setTotalSessionsPurchased(credit.getTotalSessionsPurchased());
        dto.setTotalSessionsUsed(credit.getTotalSessionsUsed());
        dto.setLastPurchaseAt(credit.getLastPurchaseAt());
        dto.setLastUsedAt(credit.getLastUsedAt());
        return dto;
    }
}
