package com.fit.userservice.service;

import com.fit.userservice.dto.UserProgressDTO;
import com.fit.userservice.entity.StudyDate;
import com.fit.userservice.entity.UserProgress;
import com.fit.userservice.mapper.UserProgressMapper;
import com.fit.userservice.repository.StudyDateRepository;
import com.fit.userservice.repository.UserProgreeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProgressService {
    private final UserProgreeRepository userProgressRepository;
    private final StudyDateRepository studyDateRepository;
    private final UserProgressMapper userProgressMapper;

    // default zone; nếu app có timezone per-user, lấy zone từ user profile
    private final ZoneId defaultZone = ZoneId.of("Asia/Ho_Chi_Minh");

    @Transactional
    public void recordLogin(UUID userId, Instant loginTsUtc) {
        UserProgress p = userProgressRepository.findById(userId)
                .orElseGet(() -> UserProgress.builder()
                        .userId(userId)
                        .lastActivityTs(loginTsUtc)
                        .currentStreak(0)
                        .longestStreak(0)
                        .completedExercises(0L)
                        .progressPercent(0.0)
                        .build());

        // Set session start if not set
        if (p.getCurrentSessionStart() == null) {
            p.setCurrentSessionStart(loginTsUtc);
        }

        p.setLastActivityTs(loginTsUtc);

        LocalDate localDate = loginTsUtc.atZone(defaultZone).toLocalDate();
        Optional<StudyDate> opt = studyDateRepository.findByUserProgressAndStudyDate(p, localDate);

        StudyDate sd;
        if (opt.isPresent()) {
            sd = opt.get();
            if (sd.getFirstLoginTs() == null) {
                sd.setFirstLoginTs(loginTsUtc);
            }
        } else {
            // create new StudyDate
            sd = StudyDate.builder()
                    .userProgress(p)
                    .studyDate(localDate)
                    .firstLoginTs(loginTsUtc)
                    .lastLogoutTs(null)
                    .totalStudySeconds(0L)
                    .sessionCount(0)
                    .build();
            p.getStudyDates().add(sd);

            // update streak: new study day arrived
            updateStreakForNewStudyDate(p, localDate);
        }

        // Persist (cascade from userProgress saves StudyDate)
        userProgressRepository.save(p);
    }

    @Transactional
    public void recordLogout(UUID userId, Instant logoutTsUtc) {
        UserProgress p = userProgressRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("UserProgress not found for user: " + userId));

        Instant sessionStart = p.getCurrentSessionStart();
        if (sessionStart == null) {
            // no open session recorded — still record lastActivity and lastLogout on StudyDate
            sessionStart = null;
        }

        p.setLastActivityTs(logoutTsUtc);

        LocalDate localDate = logoutTsUtc.atZone(defaultZone).toLocalDate();
        StudyDate sd = studyDateRepository.findByUserProgressAndStudyDate(p, localDate)
                .orElseGet(() -> {
                    StudyDate s = StudyDate.builder()
                            .userProgress(p)
                            .studyDate(localDate)
                            .totalStudySeconds(0L)
                            .sessionCount(0)
                            .build();
                    p.getStudyDates().add(s);
                    // update streak for new study date
                    updateStreakForNewStudyDate(p, localDate);
                    return s;
                });

        // Update firstLogin if missing (possible if login wasn't recorded)
        if (sd.getFirstLoginTs() == null && sessionStart != null) {
            sd.setFirstLoginTs(sessionStart);
        }

        // Add duration if we had a recorded sessionStart
        if (sessionStart != null) {
            long seconds = Duration.between(sessionStart, logoutTsUtc).getSeconds();
            sd.setTotalStudySeconds((sd.getTotalStudySeconds() == null ? 0L : sd.getTotalStudySeconds()) + Math.max(0, seconds));
            sd.setSessionCount((sd.getSessionCount() == null ? 0 : sd.getSessionCount()) + 1);
        }

        sd.setLastLogoutTs(logoutTsUtc);

        // clear open session
        p.setCurrentSessionStart(null);

        userProgressRepository.save(p);
    }

    private void updateStreakForNewStudyDate(UserProgress p, LocalDate newDate) {
        LocalDate last = p.getLastStudyDate();
        if (last != null && newDate.isBefore(last)) {
            // bạn có thể log và return
            log.warn("Ignored backdated study date {} for user {}", newDate);
            return;
        }

        if (last == null) {
            p.setCurrentStreak(1);
        } else if (last.equals(newDate)) {
            // same day (shouldn't happen for "new" but safe)
            log.info(" study date has been recorded");
        } else if (last.plusDays(1).equals(newDate)) {
            p.setCurrentStreak((p.getCurrentStreak() == null ? 0 : p.getCurrentStreak()) + 1);
        } else {
            p.setCurrentStreak(1);
        }

        p.setLastStudyDate(newDate);

        if (p.getLongestStreak() == null || p.getCurrentStreak() > p.getLongestStreak()) {
            p.setLongestStreak(p.getCurrentStreak());
        }
    }
    public UserProgressDTO getUserProgress(UUID userId) {
        UserProgress userProgress=userProgressRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("UserProgress not found for user: " + userId));
        UserProgressDTO pro=userProgressMapper.toUserProgressDTO(userProgress);
        return pro;
    }
}
