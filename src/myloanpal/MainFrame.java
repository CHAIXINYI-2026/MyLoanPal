package myloanpal;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;


/**
 * The main window, opened after a successful login. A student sees the
 * student features and an admin sees the admin tools. Team members replace
 * the placeholder tabs with their own panels when their features are ready.
 */
public class MainFrame extends JFrame {

    public MainFrame(User user, PetManager petManager) {
        super("MyLoanPal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        TransactionManager txManager = new TransactionManager();
        txManager.loadAll();

        String userId = user.getUserId();
        boolean isAdmin = user instanceof Admin;
        AIHelper ai = new AIHelper();
        PetCoordinator coordinator = new PetCoordinator(petManager);

        // Save the pets when the window is closed.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                petManager.save();
            }
        });

        // Top bar: who is logged in, and the Log out button.
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        topBar.add(new JLabel("Logged in as " + userId + (isAdmin ? " (Admin)" : " (Student)")),
                BorderLayout.WEST);
        JButton logoutButton = new JButton("Log out");
        logoutButton.addActionListener(e -> {
            petManager.save();
            dispose();
            Main.showLogin();
        });
        topBar.add(logoutButton, BorderLayout.EAST);

        // Tabs depend on the role.
        JTabbedPane tabs = new JTabbedPane();
        if (isAdmin) {
            tabs.addTab("Admin", new PlaceholderPanel("Admin tools", "YAO SHUXIN"));
        } else {
            TransactionPanel transactionPanel = new TransactionPanel(txManager, userId);
            transactionPanel.setPetCoordinator(coordinator);
            tabs.addTab("Transactions", transactionPanel);
            tabs.addTab("Budget & Savings", new BudgetSavingsPanel(txManager, userId));
            tabs.addTab("Loan", new PlaceholderPanel("Loan and repayment schedule", "KOIT MAY JIA"));
            tabs.addTab("Simulator", new PlaceholderPanel("Repayment simulator", "KOIT MAY JIA"));

            Pet pet = null;
            try {
                pet = coordinator.getOrAdoptPet(userId);   // a new student adopts a pet
            } catch (InvalidInputException e) {
                System.out.println("Could not load the pet: " + e.getMessage());
            }
            PetPanel petPanel = null;
            if (pet != null) {
                petPanel = new PetPanel(pet, new PetTalker(ai), () -> petManager.save());
                tabs.addTab("My Pet", petPanel);
            } else {
                tabs.addTab("My Pet", new PlaceholderPanel("Pet unavailable", "see the console"));
            }

            AdvicePanel advicePanel = new AdvicePanel(new RepaymenCoach(ai), userId);
            advicePanel.setTransactionManager(txManager);
            tabs.addTab("Repayment Advice", advicePanel);

            // Refresh the pet page whenever it is opened.
            final PetPanel shownPetPanel = petPanel;
            tabs.addChangeListener(e -> {
                if (shownPetPanel != null && tabs.getSelectedComponent() == shownPetPanel) {
                    shownPetPanel.refresh();
                }
            });
        }

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        }
    }

