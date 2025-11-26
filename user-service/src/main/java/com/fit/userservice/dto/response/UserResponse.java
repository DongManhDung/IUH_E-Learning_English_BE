package com.fit.userservice.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import com.fit.userservice.constant.UserLevel;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String id;
    String username;
    String email;

    String avatarurl;

    String fullname;
    LocalDate dob;
    String avatarurl;

    String phoneNumber;
    int points;
    Set<RoleResponse> roles;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    UserLevel userLevel;
}
