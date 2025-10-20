import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BookingWindow extends JFrame {
    private JComboBox<String> sourceCombo, destCombo, categoryCombo, travelTypeCombo;
    private JTextField nameField, ageField;
    private JLabel fareLabel;

    public BookingWindow() {
        setTitle("Book a New Ticket");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Form Fields ---
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Passenger Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        ageField = new JTextField(5);
        add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        String[] categories = {"Adult", "Child", "Senior"};
        categoryCombo = new JComboBox<>(categories);
        add(categoryCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Source:"), gbc);
        gbc.gridx = 1;
        sourceCombo = new JComboBox<>();
        add(sourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Destination:"), gbc);
        gbc.gridx = 1;
        destCombo = new JComboBox<>();
        add(destCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        add(new JLabel("Travel Type:"), gbc);
        gbc.gridx = 1;
        String[] travelTypes = {"Day", "Night"};
        travelTypeCombo = new JComboBox<>(travelTypes);
        add(travelTypeCombo, gbc);

        // --- Fare Display ---
        gbc.gridx = 0; gbc.gridy = 6;
        fareLabel = new JLabel("Calculated Fare: $0.00");
        fareLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(fareLabel, gbc);

        // --- Buttons ---
        JButton calculateFareButton = new JButton("Calculate Fare");
        gbc.gridx = 1; gbc.gridy = 6;
        add(calculateFareButton, gbc);

        JButton bookButton = new JButton("Book Ticket");
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(bookButton, gbc);

        // --- Load initial data ---
        loadRouteDropdowns();

        // --- Action Listeners ---
        calculateFareButton.addActionListener(e -> calculateFare());
        bookButton.addActionListener(e -> bookTicket());
    }

    private void loadRouteDropdowns() {
        List<String[]> routes = DatabaseHelper.getAllRoutes();
        sourceCombo.addItem("Select Source");
        destCombo.addItem("Select Destination");

        // Use a Set to avoid duplicate city names
        java.util.Set<String> sources = new java.util.HashSet<>();
        java.util.Set<String> destinations = new java.util.HashSet<>();

        for (String[] route : routes) {
            sources.add(route[1]);
            destinations.add(route[2]);
        }

        for (String s : sources) sourceCombo.addItem(s);
        for (String d : destinations) destCombo.addItem(d);
    }

    private double calculateFare() {
        String source = (String) sourceCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        String category = (String) categoryCombo.getSelectedItem();
        String travelType = (String) travelTypeCombo.getSelectedItem();

        if (source.equals("Select Source") || dest.equals("Select Destination")) {
            JOptionPane.showMessageDialog(this, "Please select a valid route.", "Error", JOptionPane.ERROR_MESSAGE);
            return 0;
        }

        // Fares array: [fare_day, fare_night, route_id]
        double[] fares = DatabaseHelper.getRouteFares(source, dest);
        if (fares == null) {
            JOptionPane.showMessageDialog(this, "No direct route found.", "Error", JOptionPane.ERROR_MESSAGE);
            return 0;
        }

        double baseFare = (travelType.equals("Day")) ? fares[0] : fares[1];
        double finalFare = baseFare;

        // Apply discounts
        if (category.equals("Child")) {
            finalFare = baseFare * 0.50; // 50% discount
        } else if (category.equals("Senior")) {
            finalFare = baseFare * 0.70; // 30% discount
        }

        fareLabel.setText(String.format("Calculated Fare: $%.2f", finalFare));
        return finalFare;
    }

    private void bookTicket() {
        // 1. Recalculate fare to ensure it's accurate
        double finalFare = calculateFare();
        if (finalFare == 0) {
            // Check if the route was just invalid
            if (fareLabel.getText().contains("$0.00")){
                JOptionPane.showMessageDialog(this, "Please calculate a valid fare first.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Cannot book ticket with $0.00 fare.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        // 2. Get other details
        String name = nameField.getText();
        String ageStr = ageField.getText();
        String category = (String) categoryCombo.getSelectedItem();
        String source = (String) sourceCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        String travelType = (String) travelTypeCombo.getSelectedItem();

        if (name.isEmpty() || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill passenger name and age.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            // Get route_id from the fares array: [fare_day, fare_night, route_id]
            int routeId = (int) DatabaseHelper.getRouteFares(source, dest)[2];

            // 3. Insert into database
            boolean success = DatabaseHelper.insertBooking(name, age, category, routeId, travelType, finalFare);

            if (success) {
                JOptionPane.showMessageDialog(this, "Booking Successful!\nName: " + name + "\nFare: $" + finalFare);
                // Clear fields
                nameField.setText("");
                ageField.setText("");
                sourceCombo.setSelectedIndex(0);
                destCombo.setSelectedIndex(0);
                fareLabel.setText("Calculated Fare: $0.00");
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}