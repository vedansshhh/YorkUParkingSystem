package com.yorku.parking.service;

import com.yorku.parking.utils.CSVHandler;

import java.io.IOException;

/**
 * Checks logins for clients, managers and super managers.
 */
public class AuthService {
    private static final String USERS_FILE = "src/main/resources/users.csv";

    /** Returns true if the account exists, the password and role match, and it isn't disabled. */
    public boolean authenticate(String username, String password, String role) {
        if (username == null || password == null || role == null || username.isEmpty()) return false;

        try {
            for (String row : CSVHandler.readRows(USERS_FILE)) {
                String[] parts = row.split(",");
                if (parts.length >= 3
                        && parts[0].equalsIgnoreCase(username)
                        && parts[1].equals(password)
                        && parts[2].equalsIgnoreCase(role)) {
                    return parts.length < 4 || !parts[3].trim().equalsIgnoreCase("disabled");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
