package com.yorku.parking.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class BookingUtil {
	public static List<String> getBookingsForUser(String username) {
		List<String> bookings = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader("src/main/resources/bookings.csv"))) {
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

	public static void updateSpaceStatus(String spaceInfo, String status) {
		List<String> lines = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader("src/main/resources/parking_spaces.csv"))) {
			String line;
			while ((line = br.readLine()) != null) {
				String[] parts = line.split(",");
				if (parts.length >= 3 && (parts[0] + " - " + parts[1] + " (" + parts[2] + ")").equals(spaceInfo)) {
					lines.add(parts[0] + "," + parts[1] + "," + status); // overwrite status
				} else {
					lines.add(line); // keep line as is
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		try (PrintWriter writer = new PrintWriter(new FileWriter("src/main/resources/parking_spaces.csv"))) {
			for (String updatedLine : lines) {
				writer.println(updatedLine);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Changes a space such as "PS001-A1" from one status to another.
	 * Returns false if the space doesn't exist or isn't in the expected status.
	 */
	public static boolean setSpaceStatus(String spaceId, String from, String to) throws IOException {
		List<String> rows = CSVHandler.readRows("src/main/resources/parking_spaces.csv");
		for (int i = 0; i < rows.size(); i++) {
			String[] parts = rows.get(i).split(",");
			if (parts.length == 3 && (parts[0] + "-" + parts[1]).equalsIgnoreCase(spaceId)
					&& parts[2].equalsIgnoreCase(from)) {
				rows.set(i, parts[0] + "," + parts[1] + "," + to);
				CSVHandler.writeRows("src/main/resources/parking_spaces.csv", rows);
				return true;
			}
		}
		return false;
	}

	public static void removeBookingLine(String bookingLine) {
		File inputFile = new File("src/main/resources/bookings.csv");
		File tempFile = new File("src/main/resources/bookings_temp.csv");

		try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
			 PrintWriter writer = new PrintWriter(new FileWriter(tempFile))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (!line.trim().equals(bookingLine.trim())) {
					writer.println(line);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		inputFile.delete();
		tempFile.renameTo(inputFile);
	}
	
	public static void saveBooking(String username, String plate, String space, int hours) {
		String bookingId = "BK" + new java.util.Random().nextInt(1000000);
		try {
			CSVHandler.appendRow("src/main/resources/bookings.csv",
					bookingId + "," + username + "," + plate + "," + space + "," + hours);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}