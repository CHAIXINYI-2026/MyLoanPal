package myloanpal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * The login window. The user ID and password are checked with UserManager.
 * A wrong or empty entry throws InvalidInputException, which is caught here
 * and shown as a warning. A successful login opens the main window.
 */
public class LoginFrame extends JFrame {
    private UserManager userManager;
    private PetManager petManager;

    private JTextField idField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JButton loginButton = new JButton("Log in");

    public LoginFrame(UserManager userManager, PetManager petManager) {
        super("MyLoanPal - Log in");
        this.userManager = userManager;
        this.petManager = petManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 300);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("MyLoanPal", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        content.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 12));
        form.add(new JLabel("User ID"));
        form.add(idField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        content.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 8));
        bottom.add(loginButton);
        JLabel hint = new JLabel("Demo accounts are listed in the README.", SwingConstants.CENTER);
        hint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        bottom.add(hint);
        content.add(bottom, BorderLayout.SOUTH);

        add(content);
        getRootPane().setDefaultButton(loginButton);   // the Enter key presses Log in
        loginButton.addActionListener(e -> login());
    }

    /** Tries to log in. Shows a warning if the entry is not valid. */
    private void login() {
        try {
            User user = authenticate(idField.getText().trim(),
                    new String(passwordField.getPassword()));
            dispose();
            new MainFrame(user, petManager).setVisible(true);
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login failed",
                    JOptionPane.WARNING_MESSAGE);
            passwordField.setText("");
        }
    }

    /** Checks the user ID and password, or throws InvalidInputException. */
    private User authenticate(String userId, String password) throws InvalidInputException {
        if (userId.isEmpty() || password.isEmpty()) {
            throw new InvalidInputException("Please enter your user ID and password.");
        }
        User user = userManager.login(userId, password);
        if (user == null) {
            throw new InvalidInputException("Wrong user ID or password.");
        }
        return user;
    }
}