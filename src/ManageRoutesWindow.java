import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageRoutesWindow extends JFrame {
    private JTextField sourceField, destField, fareDayField, fareNightField;
    private JTable routesTable;
    private DefaultTableModel tableModel;

    public ManageRoutesWindow() {
        setTitle("Manage Bus Routes");
        setSize(800, 600);
        setLocationRelativeTo(null); // Center
        setLayout(new BorderLayout(10, 10));

        // --- Form Panel (Top) ---
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Route"));

        formPanel.add(new JLabel("Source City:"));
        sourceField = new JTextField();
        formPanel.add(sourceField);

        formPanel.add(new JLabel("Destination City:"));
        destField = new JTextField();
        formPanel.add(destField);

        formPanel.add(new JLabel("Day Fare:"));
        fareDayField = new JTextField();
        formPanel.add(fareDayField);

        formPanel.add(new JLabel("Night Fare:"));
        fareNightField = new JTextField();
        formPanel.add(fareNightField);

        JButton addButton = new JButton("Add Route");
        formPanel.add(addButton);
        add(formPanel, BorderLayout.NORTH);

        // --- Table Panel (Center) ---
        String[] columnNames = {"ID", "Source", "Destination", "Day Fare", "Night Fare"};
        tableModel = new DefaultTableModel(columnNames, 0);
        routesTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(routesTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Load existing data ---
        loadRoutesData();

        // --- Action Listeners ---
        addButton.addActionListener(e -> addRoute());
    }

    private void loadRoutesData() {
        // Clear existing rows
        tableModel.setRowCount(0);

        List<String[]> routes = DatabaseHelper.getAllRoutes();
        for (String[] route : routes) {
            tableModel.addRow(route);
        }
    }

    private void addRoute() {
        String source = sourceField.getText();
        String dest = destField.getText();
        String fareDayStr = fareDayField.getText();
        String fareNightStr = fareNightField.getText();

        if (source.isEmpty() || dest.isEmpty() || fareDayStr.isEmpty() || fareNightStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double fareDay = Double.parseDouble(fareDayStr);
            double fareNight = Double.parseDouble(fareNightStr);

            DatabaseHelper.insertRoute(source, dest, fareDay, fareNight);

            // Success
            JOptionPane.showMessageDialog(this, "Route added successfully!");
            clearFields();
            loadRoutesData(); // Refresh table

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Fares must be valid numbers", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        sourceField.setText("");
        destField.setText("");
        fareDayField.setText("");
        fareNightField.setText("");
    }
}