package myloanpal;

import javax.swing.SwingUtilities;

/**
 * Entry point of the MyLoanPal application. Opens the main window.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}