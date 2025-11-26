package com.fit.userservice.dto.request;

import java.time.LocalDate;
import java.util.List;

import com.fit.userservice.validator.DobConstraint;
import jakarta.validation.constraints.Email;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
    String username;

    String fullname;

    @Email(message = "EMAIL_INVALID")
    String email;


    String phoneNumber;
    @DobConstraint(min = 18, message = "INVALID_DOB")
    LocalDate dob;

    String avatarurl;
    List<String> roles;
}
