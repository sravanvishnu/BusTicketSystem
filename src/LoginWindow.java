import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// You would also need SQL-related imports for actual authentication

public class LoginWindow extends JFrame {
    private JTextField userField;
    private JPasswordField passField;

    public LoginWindow() {
        setTitle("System Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Components
        JLabel userLabel = new JLabel("Username:");
        userField = new JTextField(15);
        JLabel passLabel = new JLabel("Password:");
        passField = new JPasswordField(15);
        JButton loginButton = new JButton("Login");

        // Layout
        gbc.gridx = 0; gbc.gridy = 0;
        add(userLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        add(passLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(loginButton, gbc);

        // Action Listener for Login Button
        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            // --- IMPORTANT: Authentication Logic ---
            // In a real app, you'd query the 'users' table.
            // For this example, let's use a simple check.
            if (username.equals("admin") && password.equals("pass")) {
                // On successful login
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose(); // Close the login window

                // Open the dashboard
                Dashboard dashboard = new Dashboard();
                dashboard.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}