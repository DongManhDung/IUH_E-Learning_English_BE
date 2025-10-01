package com.fit.communityservice.DTO.resquest;

import com.fit.communityservice.enums.ReactType;
import lombok.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReactRequest {
    private Long userId;
    private ReactType reactType;
}
