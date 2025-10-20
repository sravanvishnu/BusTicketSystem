import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Initialize the database on startup
        DatabaseHelper.initializeDatabase();

        // Run the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginWindow loginWindow = new LoginWindow();
            loginWindow.setVisible(true);
        });
    }
}