package com.yorku.parking.service;

import com.yorku.parking.utils.BookingUtil;
import com.yorku.parking.utils.CSVHandler;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BookingService {
    private static final String BOOKINGS_FILE = "src/main/resources/bookings.csv";
    private static final String USERS_FILE = "src/main/resources/users.csv";

    public List<String> getBookingsForUser(String username) {
        List<String> bookings = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[1].equals(username)) {
                    bookings.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /** Removes the booking and makes its space available again. */
    public boolean cancelBooking(String selectedBooking) {
        try {
            String parkingSpot = selectedBooking.split(",")[3].trim();
            List<String> rows = CSVHandler.readRows(BOOKINGS_FILE);
            if (!rows.removeIf(row -> row.trim().equals(selectedBooking.trim()))) return false;
            CSVHandler.writeRows(BOOKINGS_FILE, rows);
            BookingUtil.setSpaceStatus(parkingSpot, "Occupied", "Available");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Ends a booking once its balance is paid, which frees the space. */
    public boolean completeBooking(String booking) {
        return cancelBooking(booking);
    }

    public boolean extendBooking(String selectedBooking, int newDuration) {
        String[] parts = selectedBooking.split(",");
        if (parts.length < 5) return false;

        try {
            List<String> rows = CSVHandler.readRows(BOOKINGS_FILE);
            int index = rows.indexOf(selectedBooking);
            if (index < 0) return false;
            parts[4] = String.valueOf(newDuration);
            rows.set(index, String.join(",", parts));
            CSVHandler.writeRows(BOOKINGS_FILE, rows);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getUserRole(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3 && parts[0].equalsIgnoreCase(username)) {
                    return parts[2];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "visitor";
    }

    public double calculateRate(String role) {
        return switch (role.toLowerCase()) {
            case "student" -> 5.0;
            case "faculty" -> 8.0;
            case "nonfaculty" -> 10.0;
            default -> 15.0;
        };
    }

}
