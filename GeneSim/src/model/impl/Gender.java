package model.impl;

import java.util.Random;

// Gender.java – 성별 정의

public enum Gender {
    MALE, FEMALE;

    private static final Random RAND = new Random();

    public static Gender random() {
        return RAND.nextBoolean() ? MALE : FEMALE;
    }
}