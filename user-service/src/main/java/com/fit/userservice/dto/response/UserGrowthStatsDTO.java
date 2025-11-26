package com.fit.userservice.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserGrowthStatsDTO {
    Long newUsersCount;
    Long totalUsersBeforePeriod;
    Long totalUsersAfterPeriod;
    Double growthRate; // Percentage
    String startDate;
    String endDate;
}
