package com.fit.userservice.controller;

import com.fit.userservice.dto.UserProgressDTO;
import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.service.UserProgressService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/user-service/api/progress")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserProgressController {
    UserProgressService userProgressService;

    @GetMapping("/{userId}")
    public ApiResponse<UserProgressDTO> getUserProgress(@PathVariable UUID userId) {
        return ApiResponse.<UserProgressDTO>builder()
                .result(userProgressService.getUserProgress(userId))
                .build();
    }
}
