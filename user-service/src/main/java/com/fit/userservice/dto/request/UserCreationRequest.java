package com.fit.userservice.dto.request;


import java.time.LocalDate;

import com.fit.userservice.validator.DobConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

public class UserCreationRequest {
    @Size(min=4, message="USERNAME-INVALID")
    String username;
    @Size(min=6, message = "PASSWORD_INVALID")
    String password;

    @NotBlank(message = "EMAIL_REQUIRED")
    @Email(message="EMAIL_INVALID")
    String email;
    @NotBlank(message = "FULLNAME_REQUIRED")
    String fullname;
//    @DobConstraint(min = 10, message = "INVALID_DOB")
    LocalDate dob;
    String phoneNumber;

}
