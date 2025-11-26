package com.fit.userservice.service;

import com.fit.userservice.dto.UserProgressDTO;
import com.fit.userservice.dto.response.ActiveUserDTO;
import com.fit.userservice.dto.response.ActiveUsersResponseDTO;
import com.fit.userservice.dto.response.RetentionRateDTO;
import com.fit.userservice.dto.response.UserGrowthStatsDTO;
import com.fit.userservice.entity.StudyDate;
import com.fit.userservice.entity.User;
import com.fit.userservice.entity.UserProgress;
import com.fit.userservice.mapper.UserProgressMapper;
import com.fit.userservice.repository.StudyDateRepository;
import com.fit.userservice.repository.UserProgreeRepository;
import com.fit.userservice.repository.UserReponsitory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProgressService {
    private final UserProgreeRepository userProgressRepository;
    private final StudyDateRepository studyDateRepository;
    private final UserProgressMapper userProgressMapper;
    private final UserReponsitory userRepository;

    // default zone; nếu app có timezone per-user, lấy zone từ user profile
    private final ZoneId defaultZone = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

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

    /**
     * Lấy danh sách học viên hoạt động trong khoảng thời gian
     * (Chỉ lấy học viên, loại bỏ ADMIN và user không tồn tại)
     * @param startDate ngày bắt đầu (LocalDate hoặc String YYYY-MM-DD)
     * @param endDate ngày kết thúc (LocalDate hoặc String YYYY-MM-DD)
     * @return ActiveUsersResponseDTO
     */
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public ActiveUsersResponseDTO getActiveUsersInPeriod(LocalDate startDate, LocalDate endDate) {
        // Convert LocalDate to Instant (start of day and end of day in default zone)
        Instant startInstant = startDate.atStartOfDay(defaultZone).toInstant();
        Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(defaultZone).toInstant();

        log.info("Fetching active users between {} and {}", startInstant, endInstant);

        List<UserProgress> activeUserProgresses = userProgressRepository
                .findActiveUsersBetweenDates(startInstant, endInstant);

        // Get user IDs
        List<UUID> userIds = activeUserProgresses.stream()
                .map(UserProgress::getUserId)
                .collect(Collectors.toList());

        // Fetch user details
        Map<UUID, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userRepository.findByUserIds(userIds);
            userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        }

        // Build response - chỉ lấy học viên có User tồn tại và không phải ADMIN
        List<ActiveUserDTO> activeDTOs = new ArrayList<>();
        for (UserProgress up : activeUserProgresses) {
            User user = userMap.get(up.getUserId());
            
            // Bỏ qua nếu không tìm thấy user
            if (user == null) {
                log.debug("Skipping UserProgress {} - User not found", up.getUserId());
                continue;
            }
            
            // Bỏ qua nếu user có role ADMIN
            boolean isAdmin = user.getRoles().stream()
                    .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()));
            
            if (isAdmin) {
                log.debug("Skipping admin user: {} ({})", user.getUsername(), user.getEmail());
                continue;
            }
            
            // Chỉ thêm học viên hợp lệ
            ActiveUserDTO dto = ActiveUserDTO.builder()
                    .userId(up.getUserId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullname(user.getFullname())
                    .lastActivityTs(up.getLastActivityTs() != null ? 
                            up.getLastActivityTs().toString() : null)
                    .currentStreak(up.getCurrentStreak())
                    .completedExercises(up.getCompletedExercises())
                    .progressPercent(up.getProgressPercent())
                    .build();
            activeDTOs.add(dto);
        }

        return ActiveUsersResponseDTO.builder()
                .totalActiveUsers((long) activeDTOs.size())
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .users(activeDTOs)
                .build();
    }

    /**
     * Thống kê số lượng học viên mới tăng trong khoảng thời gian
     * @param startDate ngày bắt đầu
     * @param endDate ngày kết thúc
     * @return UserGrowthStatsDTO
     */
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public UserGrowthStatsDTO getUserGrowthStats(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        log.info("Calculating user growth between {} and {}", startDateTime, endDateTime);

        // Số user được tạo trong khoảng thời gian
        List<User> newUsers = userRepository.findUsersCreatedBetweenDates(startDateTime, endDateTime);
        Long newUsersCount = (long) newUsers.size();

        // Tổng số user trước khoảng thời gian
        Long totalUsersBeforePeriod = userRepository.countUsersCreatedBefore(startDateTime);

        // Tổng số user sau khoảng thời gian
        Long totalUsersAfterPeriod = totalUsersBeforePeriod + newUsersCount;

        // Tính growth rate
        Double growthRate = 0.0;
        if (totalUsersBeforePeriod > 0) {
            growthRate = (newUsersCount.doubleValue() / totalUsersBeforePeriod.doubleValue()) * 100.0;
        }

        return UserGrowthStatsDTO.builder()
                .newUsersCount(newUsersCount)
                .totalUsersBeforePeriod(totalUsersBeforePeriod)
                .totalUsersAfterPeriod(totalUsersAfterPeriod)
                .growthRate(Math.round(growthRate * 100.0) / 100.0) // Round to 2 decimal places
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .build();
    }

    /**
     * Tính tỷ lệ giữ chân học viên (retention rate)
     * @param weeks số tuần để tính (mặc định 1 tuần)
     * @return RetentionRateDTO
     */
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public RetentionRateDTO getRetentionRate(int weeks) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusWeeks(weeks);

        Instant startInstant = startDate.atStartOfDay(defaultZone).toInstant();
        Instant endInstant = endDate.atTime(LocalTime.MAX).atZone(defaultZone).toInstant();

        log.info("Calculating retention rate for {} weeks: {} to {}", weeks, startDate, endDate);

        // Số user có hoạt động ở đầu kỳ (trong tuần đầu tiên)
        LocalDate firstWeekEnd = startDate.plusWeeks(1);
        Instant firstWeekEndInstant = firstWeekEnd.atTime(LocalTime.MAX).atZone(defaultZone).toInstant();
        
        Long totalUsersAtStart = userProgressRepository
                .countActiveUsersBetweenDates(startInstant, firstWeekEndInstant);

        // Số user vẫn còn hoạt động ở cuối kỳ (trong tuần cuối)
        LocalDate lastWeekStart = endDate.minusWeeks(1);
        Instant lastWeekStartInstant = lastWeekStart.atStartOfDay(defaultZone).toInstant();
        
        Long activeUsersAtEnd = userProgressRepository
                .countActiveUsersBetweenDates(lastWeekStartInstant, endInstant);

        // Tính retention rate
        Double retentionRate = 0.0;
        if (totalUsersAtStart > 0) {
            retentionRate = (activeUsersAtEnd.doubleValue() / totalUsersAtStart.doubleValue()) * 100.0;
        }

        String period = weeks == 1 ? "1 week" : weeks + " weeks";

        return RetentionRateDTO.builder()
                .totalUsersAtStart(totalUsersAtStart)
                .activeUsersAtEnd(activeUsersAtEnd)
                .retentionRate(Math.round(retentionRate * 100.0) / 100.0) // Round to 2 decimal places
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .period(period)
                .build();
    }
}
