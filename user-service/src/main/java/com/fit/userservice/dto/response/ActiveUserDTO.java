package com.fit.userservice.dto.response;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActiveUserDTO {
    UUID userId;
    String username;
    String email;
    String fullname;
    String lastActivityTs;
    Integer currentStreak;
    Long completedExercises;
    Double progressPercent;
}
