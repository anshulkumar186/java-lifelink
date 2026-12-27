package com.lifelink.util;

/**
 * Small CLI helper to generate PBKDF2 password hashes for SQL seed data.
 * Usage: java com.lifelink.util.PasswordHashGenerator Admin@123 Donor@123 User@123
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        String[] inputs = args.length > 0 ? args : new String[]{"Admin@123", "Donor@123", "Requester@123"};
        for (String pwd : inputs) {
            System.out.println(pwd + " => " + PasswordUtil.hashPassword(pwd));
        }
    }
}
