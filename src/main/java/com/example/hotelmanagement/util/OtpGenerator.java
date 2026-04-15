package com.example.hotelmanagement.util;

import java.security.SecureRandom;

public class OtpGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateOtp() {
        int otp = 1000 + secureRandom.nextInt(9000);
        return String.valueOf(otp);
    }


}
