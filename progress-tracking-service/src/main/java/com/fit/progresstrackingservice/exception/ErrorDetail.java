package com.fit.progresstrackingservice.exception;


import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorDetail {
    private String message;
    private String error;
    private LocalDateTime timestamp;
}
