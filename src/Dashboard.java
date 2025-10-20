import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Dashboard - Bus Ticket System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel headerLabel = new JLabel("Welcome to the Bus Ticket Booking System", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        // Navigation Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        JButton bookTicketButton = new JButton("Book a New Ticket");
        JButton viewBookingsButton = new JButton("View All Bookings");
        JButton manageRoutesButton = new JButton("Manage Bus Routes");

        // Style buttons
        bookTicketButton.setFont(new Font("Arial", Font.PLAIN, 18));
        viewBookingsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        manageRoutesButton.setFont(new Font("Arial", Font.PLAIN, 18));

        buttonPanel.add(bookTicketButton);
        buttonPanel.add(viewBookingsButton);
        buttonPanel.add(manageRoutesButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Add action listeners to navigate to other windows
        bookTicketButton.addActionListener(e -> {
            // Open Booking Window
            BookingWindow bookingWindow = new BookingWindow();
            bookingWindow.setVisible(true);
            // We don't dispose() the dashboard, just open the new window
        });

        viewBookingsButton.addActionListener(e -> {
            // Open View Bookings Window
            JOptionPane.showMessageDialog(this, "View Bookings Window will open here.");
            // This is the next window to build!
        });

        manageRoutesButton.addActionListener(e -> {
            // Open Manage Routes Window
            ManageRoutesWindow routesWindow = new ManageRoutesWindow();
            routesWindow.setVisible(true);
        });

        add(mainPanel);
    }
}