package com.FoodAppApplication.Util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Print hashed passwords
        System.out.println("shivam1234 -> " + encoder.encode("shivam1234"));
        System.out.println("aman1234  -> " + encoder.encode("aman1234"));
        System.out.println("raj1234   -> " + encoder.encode("raj1234"));
    }
}
