package com.fit.userservice.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RetentionRateDTO {
    Long totalUsersAtStart;
    Long activeUsersAtEnd;
    Double retentionRate; // Percentage
    String startDate;
    String endDate;
    String period; // e.g., "1 week", "1 month"
}
