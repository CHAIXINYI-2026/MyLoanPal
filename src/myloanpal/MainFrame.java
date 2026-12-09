package myloanpal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    private final Color LIGHT_BLUE =
            new Color(223, 243, 233);

    private final Color LIGHT_GREEN =
            new Color(205, 224, 209);

    private final Color DARK_BLUE =
            new Color(70, 86, 77);

    private final Color WHITE = Color.WHITE;

    public MainFrame(User user, PetManager petManager) {

        super("MyLoanPal");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);

        setMinimumSize(
                new java.awt.Dimension(900, 650));

        setLocationRelativeTo(null);

        // Load transactions
        TransactionManager txManager =
                new TransactionManager();
        
        LoanManager loanManager = new LoanManager();
                loanManager.load();
                
        PaymentManager paymentManager = new PaymentManager();
                paymentManager.load();

        txManager.loadAll();

        String userId = user.getUserId();

        boolean isAdmin =
                user instanceof Admin;

        AIHelper ai = new AIHelper();
        
        petManager.load();

        PetCoordinator coordinator =
                new PetCoordinator(petManager);

        // Save pets when closing
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                txManager.saveAll();
                petManager.save();
            }
        });

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(LIGHT_BLUE);

        // Top bar
        JPanel topBar =
                new JPanel(new BorderLayout());

        topBar.setBackground(LIGHT_GREEN);

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 18, 12, 18));

        JLabel welcomeLabel =
                new JLabel(
                        "Welcome to MyLoanPal  |  Logged in as "
                        + userId
                        + (isAdmin
                                ? " (Admin)"
                                : " (Student)"));

        welcomeLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 15));

        welcomeLabel.setForeground(
                new Color(55, 82, 65));

        topBar.add(
                welcomeLabel, BorderLayout.WEST);

        JButton logoutButton =
                new JButton("Log out");

        logoutButton.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        logoutButton.setBackground(WHITE);
        logoutButton.setForeground(DARK_BLUE);

        logoutButton.setFocusPainted(false);

        logoutButton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(190, 215, 195), 1),
                        BorderFactory.createEmptyBorder(
                                8, 20, 8, 20)));

        logoutButton.addActionListener(e -> {

            txManager.saveAll();
            petManager.save();
            

            dispose();

            Main.showLogin();
        });

        topBar.add(
                logoutButton, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs =
                new JTabbedPane();

        tabs.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        tabs.setBackground(LIGHT_BLUE);
        tabs.setForeground(DARK_BLUE);

        tabs.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 5, 5, 5));

        if (isAdmin) {

            tabs.addTab(
                    "Admin",
                    new AdminPanel(
                            txManager,
                              petManager));

        } else {

            // Get current user's pet
            Pet pet = null;

            try {

                pet = coordinator.getOrAdoptPet(userId);

            } catch (InvalidInputException e) {

                System.out.println(
                        "Could not load the pet: "
                        + e.getMessage());
            }

            final Pet currentPet = pet;

            // Transactions
            TransactionPanel transactionPanel =
                    new TransactionPanel(
                            txManager,
                            userId);

            transactionPanel.setPetCoordinator(
                    coordinator);

            tabs.addTab(
                    "Transactions",
                    transactionPanel);

            // Budget & Savings
            // No Coins reward functions in this page.
                tabs.addTab(
            "Budget & Savings",
            new BudgetSavingsPanel(
                    txManager,
                    userId));

            // Loan
            tabs.addTab(
                "Loan",
                new LoanPanel(loanManager, paymentManager, userId));
            
            // Simulator
            tabs.addTab(
                    "Simulator",
                    new SimulatorPanel(loanManager, userId));

            // My Pet
            final PetPanel petPanel;

            if (currentPet != null) {

                petPanel = new PetPanel(
                        currentPet,
                        new PetTalker(ai),
                        () -> petManager.save(),
                        txManager,
                        petManager,
                        userId);

                tabs.addTab(
                        "My Pet",
                        petPanel);

            } else {

                petPanel = null;

                tabs.addTab(
                        "My Pet",
                        new PlaceholderPanel(
                                "Pet unavailable",
                                "see the console"));
            }

            // Repayment advice
            AdvicePanel advicePanel =
                    new AdvicePanel(
                            new RepaymentCoach(ai),
                            userId);

            advicePanel.setTransactionManager(
                    txManager);

            tabs.addTab(
                    "Repayment Advice",
                    advicePanel);

            // Refresh pet when opening My Pet
            tabs.addChangeListener(e -> {

                if (petPanel != null
                        && tabs.getSelectedComponent() == petPanel) {

                    petPanel.refresh();
                }
            });
        }

        mainPanel.add(
                topBar, BorderLayout.NORTH);

        mainPanel.add(
                tabs, BorderLayout.CENTER);

        add(mainPanel);

        MintTheme.applyTo(
                this.getContentPane());
    }
}