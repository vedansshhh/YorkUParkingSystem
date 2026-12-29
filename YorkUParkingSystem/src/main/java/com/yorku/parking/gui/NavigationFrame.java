package com.yorku.parking.gui;

import com.yorku.parking.service.BookingService;
import com.yorku.parking.service.ParkingService;

import javax.swing.*;
import java.awt.*;

public class NavigationFrame extends JFrame {
    private JTextField spaceIdField;
    private JTextArea outputArea;
    private JButton navigateButton;
    private JButton refreshButton;
    private JButton backButton;

    public NavigationFrame(String username) {
        setTitle("Navigation - " + username);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Enter Parking Space ID:"));
        spaceIdField = new JTextField(10);
        inputPanel.add(spaceIdField);

        navigateButton = new JButton("Find Route");
        navigateButton.addActionListener(e -> navigateToSpace());
        inputPanel.add(navigateButton);

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> spaceIdField.setText(""));
        inputPanel.add(refreshButton);

        backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            dispose();
            new DashboardFrame(username, false);
        });
        inputPanel.add(backButton);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        showBookedSpace(username);
        setVisible(true);
    }

    private void navigateToSpace() {
        String id = spaceIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Parking Space ID.");
            return;
        }

        String[] space = new ParkingService().findSpace(id);
        if (space == null) {
            outputArea.setText("❌ Parking Space ID not found. Use the format PS001-A1.");
            return;
        }

        String lot = space[0];
        String spot = space[1];
        outputArea.setText("📍 Navigation Details\n---------------------------\n");
        outputArea.append("📌 Lot: " + lot + "\n");
        outputArea.append("🔹 Space: " + spot + "\n");
        outputArea.append("🚦 Status: " + space[2] + "\n\n");

        outputArea.append("➡ Directions:\n");
        outputArea.append("1. Enter campus gate 3\n");
        outputArea.append("2. Follow signs to Lot " + lot + "\n");
        outputArea.append("3. Find your spot: " + spot + "\n");
    }

    /** Fills in the space from the user's first booking, if they have one. */
    private void showBookedSpace(String username) {
        for (String booking : new BookingService().getBookingsForUser(username)) {
            String[] parts = booking.split(",");
            if (parts.length >= 5) {
                spaceIdField.setText(parts[3]);
                navigateToSpace();
                return;
            }
        }
    }
}