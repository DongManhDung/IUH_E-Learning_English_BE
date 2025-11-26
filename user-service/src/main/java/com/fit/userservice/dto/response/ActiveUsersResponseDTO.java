package com.fit.userservice.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActiveUsersResponseDTO {
    Long totalActiveUsers;
    String startDate;
    String endDate;
    List<ActiveUserDTO> users;


}
