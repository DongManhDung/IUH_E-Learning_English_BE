package com.fit.communityservice.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private static final AtomicLong counter = new AtomicLong(0);

    public static Long renderId() {
        long timePart = System.currentTimeMillis();   // 13 chữ số
        long countPart = counter.getAndIncrement() % 1000; // thêm số tăng dần
        return timePart * 1000 + countPart;
    }


}
