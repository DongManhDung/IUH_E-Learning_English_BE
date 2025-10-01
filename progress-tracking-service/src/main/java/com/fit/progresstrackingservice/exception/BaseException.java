package com.fit.progresstrackingservice.exception;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Setter
@Getter
public class BaseException extends RuntimeException {
    private String code;
    private String message;
}
