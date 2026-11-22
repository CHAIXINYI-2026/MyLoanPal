package myloanpal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the MyLoanPal application. Opens the main window.
 */
public class Main {
    public static void main(String[] args) {
        // Use the Nimbus look if it is available, otherwise keep the default look.
        try {
            UIManager.LookAndFeelInfo[] looks = UIManager.getInstalledLookAndFeels();
            for (int i = 0; i < looks.length; i++) {
                if (looks[i].getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(looks[i].getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // keep the default look
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}