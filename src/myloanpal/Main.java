package myloanpal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the MyLoanPal application. Opens the login window.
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
        CloudSyncService.pullAllFromCloud();
        JavaBackendServer.start(8080);
        SwingUtilities.invokeLater(() -> showLogin());
        
    }

    /** Loads the users and pets from the data files and shows the login window. */
    public static void showLogin() {
        UserManager userManager = new UserManager();
        PetManager petManager = new PetManager();
        petManager.load();
        new LoginFrame(userManager, petManager).setVisible(true);
    }
}