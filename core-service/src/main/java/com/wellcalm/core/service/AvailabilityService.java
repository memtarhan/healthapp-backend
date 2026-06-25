package com.wellcalm.core.service;

import com.wellcalm.common.dto.AvailabilityDTO;
import com.wellcalm.common.dto.TimeSlotDTO;
import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.Availability;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.core.repository.AppointmentRepository;
import com.wellcalm.core.repository.AvailabilityRepository;
import com.wellcalm.core.repository.ExpertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final ExpertRepository expertRepository;
    private final AppointmentRepository appointmentRepository;

    public List<AvailabilityDTO> getExpertAvailability(Long expertId) {
        return availabilityRepository.findByExpertIdOrderByDayOfWeekAscStartTimeAsc(expertId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AvailabilityDTO createAvailability(Long expertId, AvailabilityDTO dto) {
        Expert expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        Availability availability = new Availability();
        availability.setExpert(expert);
        availability.setDayOfWeek(dto.getDayOfWeek());
        availability.setStartTime(dto.getStartTime());
        availability.setEndTime(dto.getEndTime());
        availability.setActive(true);

        availability = availabilityRepository.save(availability);
        log.info("Created availability for expert {}: {} {} - {}", expertId, dto.getDayOfWeek(), dto.getStartTime(), dto.getEndTime());

        return toDTO(availability);
    }

    @Transactional
    public AvailabilityDTO updateAvailability(Long id, AvailabilityDTO dto) {
        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Availability not found"));

        if (dto.getDayOfWeek() != null) {
            availability.setDayOfWeek(dto.getDayOfWeek());
        }
        if (dto.getStartTime() != null) {
            availability.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            availability.setEndTime(dto.getEndTime());
        }
        if (dto.getActive() != null) {
            availability.setActive(dto.getActive());
        }

        availability = availabilityRepository.save(availability);
        log.info("Updated availability: {}", id);

        return toDTO(availability);
    }

    @Transactional
    public void deleteAvailability(Long id) {
        availabilityRepository.deleteById(id);
        log.info("Deleted availability: {}", id);
    }

    public List<TimeSlotDTO> getAvailableSlots(Long expertId, LocalDate date) {
        Expert expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        List<Availability> availabilities = availabilityRepository
                .findByExpertIdAndActiveOrderByDayOfWeekAscStartTimeAsc(expertId, true)
                .stream()
                .filter(a -> a.getDayOfWeek() == dayOfWeek)
                .collect(Collectors.toList());

        if (availabilities.isEmpty()) {
            return new ArrayList<>();
        }

        // Get existing appointments for this date
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<Appointment> appointments = appointmentRepository
                .findByExpertIdOrderByStartTimeDesc(expertId)
                .stream()
                .filter(a -> a.getStartTime().toLocalDate().equals(date))
                .collect(Collectors.toList());

        List<TimeSlotDTO> slots = new ArrayList<>();
        int sessionDuration = expert.getSessionDurationMinutes() != null ? expert.getSessionDurationMinutes() : 60;

        for (Availability availability : availabilities) {
            LocalTime currentTime = availability.getStartTime();
            LocalTime endTime = availability.getEndTime();
            boolean endsAtMidnight = endTime.equals(LocalTime.MIDNIGHT);

            while (true) {
                if (currentTime.equals(LocalTime.MIDNIGHT)) break;
                LocalTime nextTime = currentTime.plusMinutes(sessionDuration);
                boolean fits = endsAtMidnight
                        ? (nextTime.isAfter(currentTime) || nextTime.equals(LocalTime.MIDNIGHT))
                        : (nextTime.isBefore(endTime) || nextTime.equals(endTime));
                if (!fits) break;

                LocalDateTime slotStart = LocalDateTime.of(date, currentTime);
                LocalDateTime slotEnd = slotStart.plusMinutes(sessionDuration);

                // Check if this slot is already booked
                boolean isBooked = appointments.stream()
                        .anyMatch(a -> (a.getStartTime().isBefore(slotEnd) && a.getEndTime().isAfter(slotStart)));

                if (!isBooked) {
                    TimeSlotDTO slot = new TimeSlotDTO();
                    slot.setStartTime(slotStart);
                    slot.setEndTime(slotEnd);
                    slot.setAvailable(true);
                    slots.add(slot);
                }

                currentTime = nextTime;
                if (currentTime.equals(LocalTime.MIDNIGHT)) break;
            }
        }

        log.info("Found {} available slots for expert {} on {}", slots.size(), expertId, date);
        return slots;
    }

    /**
     * Get weekly schedule for an expert, returned as day -> list of 30-min slot strings
     */
    public Map<String, Object> getWeeklySchedule(Long expertId) {
        List<Availability> availabilities = availabilityRepository
                .findByExpertIdAndActiveOrderByDayOfWeekAscStartTimeAsc(expertId, true);

        Map<String, Object> result = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            String dayKey = day.name().toLowerCase();
            List<String> slots = new ArrayList<>();

            for (Availability a : availabilities) {
                if (a.getDayOfWeek() == day) {
                    // Split range into 30-min slots (handle midnight endTime = 00:00)
                    LocalTime current = a.getStartTime();
                    LocalTime endTime = a.getEndTime();
                    boolean endsAtMidnight = endTime.equals(LocalTime.MIDNIGHT);
                    while (endsAtMidnight ? !current.equals(LocalTime.MIDNIGHT) : current.isBefore(endTime)) {
                        slots.add(String.format("%02d:%02d", current.getHour(), current.getMinute()));
                        current = current.plusMinutes(30);
                        if (current.equals(LocalTime.MIDNIGHT)) break;
                    }
                }
            }

            Map<String, Object> dayData = new LinkedHashMap<>();
            dayData.put("enabled", !slots.isEmpty());
            dayData.put("slots", slots);
            result.put(dayKey, dayData);
        }

        return result;
    }

    /**
     * Save weekly schedule for an expert.
     * Accepts day -> { enabled, slots[] } format, merges consecutive 30-min slots into ranges.
     */
    @Transactional
    public Map<String, Object> saveWeeklySchedule(Long expertId, Map<String, Map<String, Object>> schedule) {
        Expert expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        // Delete all existing availability for this expert
        List<Availability> existing = availabilityRepository.findByExpertId(expertId);
        availabilityRepository.deleteAll(existing);

        // Create new availability records from the schedule
        for (Map.Entry<String, Map<String, Object>> entry : schedule.entrySet()) {
            String dayKey = entry.getKey().toUpperCase();
            Map<String, Object> dayData = entry.getValue();

            Boolean enabled = (Boolean) dayData.get("enabled");
            if (enabled == null || !enabled) continue;

            @SuppressWarnings("unchecked")
            List<String> slots = (List<String>) dayData.get("slots");
            if (slots == null || slots.isEmpty()) continue;

            DayOfWeek dayOfWeek;
            try {
                dayOfWeek = DayOfWeek.valueOf(dayKey);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid day of week: {}", dayKey);
                continue;
            }

            // Sort slots and merge consecutive ones into ranges
            List<LocalTime> sortedTimes = slots.stream()
                    .map(LocalTime::parse)
                    .sorted()
                    .collect(Collectors.toList());

            List<LocalTime[]> ranges = mergeConsecutiveSlots(sortedTimes, 30);

            for (LocalTime[] range : ranges) {
                Availability availability = new Availability();
                availability.setExpert(expert);
                availability.setDayOfWeek(dayOfWeek);
                availability.setStartTime(range[0]);
                availability.setEndTime(range[1]);
                availability.setActive(true);
                availabilityRepository.save(availability);
            }
        }

        log.info("Saved weekly schedule for expert {}", expertId);
        return getWeeklySchedule(expertId);
    }

    /**
     * Merge consecutive time slots into ranges.
     * e.g., [09:00, 09:30, 10:00, 14:00, 14:30] with 30-min interval ->
     *        [[09:00, 10:30], [14:00, 15:00]]
     */
    private List<LocalTime[]> mergeConsecutiveSlots(List<LocalTime> sortedTimes, int intervalMinutes) {
        List<LocalTime[]> ranges = new ArrayList<>();
        if (sortedTimes.isEmpty()) return ranges;

        LocalTime rangeStart = sortedTimes.get(0);
        LocalTime rangeEnd = rangeStart.plusMinutes(intervalMinutes);

        for (int i = 1; i < sortedTimes.size(); i++) {
            LocalTime current = sortedTimes.get(i);
            if (current.equals(rangeEnd)) {
                // Consecutive slot, extend the range
                rangeEnd = current.plusMinutes(intervalMinutes);
            } else {
                // Gap found, save current range and start new one
                ranges.add(new LocalTime[]{rangeStart, rangeEnd});
                rangeStart = current;
                rangeEnd = current.plusMinutes(intervalMinutes);
            }
        }
        // Save last range
        ranges.add(new LocalTime[]{rangeStart, rangeEnd});

        return ranges;
    }

    private AvailabilityDTO toDTO(Availability availability) {
        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setId(availability.getId());
        dto.setPsychologistId(availability.getExpert().getId());
        dto.setDayOfWeek(availability.getDayOfWeek());
        dto.setStartTime(availability.getStartTime());
        dto.setEndTime(availability.getEndTime());
        dto.setActive(availability.getActive());
        return dto;
    }
}
