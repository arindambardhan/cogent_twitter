package com.cogent.twitter.application.dto.response;

import java.time.Instant;

public record ResponseCode(String messageCode, Instant timestamp) {

    public static ResponseCode of(String messageCode) {
        return new ResponseCode(messageCode, Instant.now());
    }
}
