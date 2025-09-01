package com.fit.userservice.dto.response;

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
public class GoogleUserInfo {
    String sub; // Google user ID
    String name; // Full name
    String givenName; // First name
    String familyName; // Last name
    String picture; // Profile picture URL
    String email;
    Boolean emailVerified;
    String locale;
}
