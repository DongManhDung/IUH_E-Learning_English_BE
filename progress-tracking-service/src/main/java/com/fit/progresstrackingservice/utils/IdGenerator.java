package com.fit.progresstrackingservice.utils;

import java.util.UUID;

public class IdGenerator {
    public static Long generateRandomId() {
        UUID uuid = UUID.randomUUID();
        return Math.abs(uuid.getMostSignificantBits());
    }
}
