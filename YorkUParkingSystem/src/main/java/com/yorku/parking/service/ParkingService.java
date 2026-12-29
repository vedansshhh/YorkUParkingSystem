package com.yorku.parking.service;

import com.yorku.parking.utils.CSVHandler;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ParkingService {
    private static final String PARKING_SPACES_FILE = "src/main/resources/parking_spaces.csv";

    public String[] loadParkingLots() {
        Set<String> lots = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PARKING_SPACES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    lots.add(parts[2].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lots.toArray(new String[0]);
    }

    public boolean setLotStatus(String selectedLot, String status) {
        if (selectedLot == null) return false;

        try {
            List<String> rows = CSVHandler.readRows(PARKING_SPACES_FILE);
            boolean hasValidRows = false;
            for (int i = 0; i < rows.size(); i++) {
                String[] parts = rows.get(i).split(",");
                if (parts.length != 4) continue;
                hasValidRows = true;
                if (parts[2].equals(selectedLot)) {
                    parts[3] = status;
                    rows.set(i, String.join(",", parts));
                }
            }
            if (!hasValidRows) return false;
            CSVHandler.writeRows(PARKING_SPACES_FILE, rows);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Finds a space by an ID such as "PS001-A1". Returns {lot, space, status}, or null. */
    public String[] findSpace(String spaceId) {
        try {
            for (String row : CSVHandler.readRows(PARKING_SPACES_FILE)) {
                String[] parts = row.split(",");
                if (parts.length == 3 && (parts[0] + "-" + parts[1]).equalsIgnoreCase(spaceId)) {
                    return parts;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getSensorData() {
        List<String> sensorData = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PARKING_SPACES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    sensorData.add("[" + parts[0] + "] Location: " + parts[1] + " | Lot: " + parts[2] + " | Status: " + parts[3]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sensorData;
    }
}