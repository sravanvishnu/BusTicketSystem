import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewBookingsWindow extends JFrame {
    private JTable bookingsTable;
    private DefaultTableModel tableModel;

    public ViewBookingsWindow() {
        setTitle("View All Bookings");
        setSize(1000, 600);
        setLocationRelativeTo(null); // Center
        setLayout(new BorderLayout());

        // --- Table Panel (Center) ---
        String[] columnNames = {
                "Booking ID", "Passenger Name", "Age", "Category",
                "Source", "Destination", "Travel Type", "Seat No.", "Final Fare"
        };
        
        // Make the table non-editable by default
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        bookingsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        bookingsTable.setRowHeight(25);
        bookingsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Load existing data ---
        loadBookingsData();
    }

    private void loadBookingsData() {
        // Clear existing rows
        tableModel.setRowCount(0);

        List<String[]> bookings = DatabaseHelper.getAllBookings();
        for (String[] booking : bookings) {
            tableModel.addRow(booking);
        }
    }
}
