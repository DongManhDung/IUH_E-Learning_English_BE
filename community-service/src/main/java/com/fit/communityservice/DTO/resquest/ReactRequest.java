package com.fit.communityservice.DTO.resquest;

import com.fit.communityservice.enums.ReactType;
import lombok.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReactRequest {
    private String userId;
    private ReactType reactType;
}
