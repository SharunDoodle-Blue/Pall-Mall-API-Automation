package com.framework.utils;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TestDataGenerator {

    private static final String[] DOMAINS = {
            "gmail.com", "yahoo.com", "outlook.com", "test.com"
    };

    // ================= EMAIL =================
    public static String randomEmail() {
        return "user_" + UUID.randomUUID() + "@" + randomDomain();
    }

    public static String duplicateEmail() {
        return "duplicate@test.com";
    }

    public static String invalidEmail() {
        return "invalid-email";
    }

    public static String longEmail() {
        return "user_" + longString(10) + "@test.com";
    }

    public static String specialCharEmail() {
        return "user!@test.com";
    }

    private static String randomDomain() {
        return DOMAINS[ThreadLocalRandom.current().nextInt(DOMAINS.length)];
    }

    // ================= PHONE =================
    public static String randomPhone() {
        long num = 9000000000L +
                ThreadLocalRandom.current().nextLong(1000000000L);
        return String.valueOf(num);
    }

    public static String shortPhone() {
        return "123";
    }

    public static String longPhone() {
        return "123456789012345";
    }

    public static String alphaPhone() {
        return "abcde12345";
    }

    // ================= NAME =================
    public static String randomName() {
        return "User_" + UUID.randomUUID().toString().substring(0, 6);
    }

    public static String specialCharName() {
        return "@@@###";
    }

    public static String longName() {
        return longString(256);
    }

    public static String longInvalidName() {
     String test=longString(300).translateEscapes().toString(); 
     test = test.toLowerCase();
     return test;
}

    // ================= PASSWORD =================
    public static String strongPassword() {
        return "Strong@" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    public static String weakPassword() {
        return "12345";
    }

    public static String noSpecialPassword() {
        return "Password123";
    }

    public static String noUppercasePassword() {
        return "strong@123";
    }

    // ================= DOB =================
    public static String validDOB() {
        int age = ThreadLocalRandom.current().nextInt(18, 60);
        return LocalDate.now().minusYears(age).toString();
    }

    public static String futureDOB() {
        return LocalDate.now().plusYears(5).toString();
    }

    public static String underAgeDOB() {
        return LocalDate.now().minusYears(10).toString();
    }

    public static String invalidDOB() {
        return "15-08-2000";
    }

    // ================= ROLE =================
    public static String validRole() {
        String[] roles = {"ADMIN", "DOCTOR", "NURSE", "PATIENT"};
        return roles[ThreadLocalRandom.current().nextInt(roles.length)];
    }

    public static String invalidRole() {
        return "INVALID_ROLE";
    }

    // ================= GENERIC =================
    public static String longString(int length) {
        return "A".repeat(length);
    }
}