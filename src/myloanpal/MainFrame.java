package myloanpal;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/**
- The main window. Each feature is one tab. Team members replace the
- placeholder tabs with their own panels when their features are ready.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("MyLoanPal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        TransactionManager txManager = new TransactionManager();
        txManager.loadAll();

        AIHelper ai = new AIHelper();

        // Load the pets from pets.txt. A first run creates the demo pet.
        PetManager petManager = new PetManager();
        petManager.load();
        Pet pet = petManager.findByUserId("U001");   // demo student until login is connected
        if (pet == null) {
            pet = new CatPet("U001", "Mochi", 60, 6);
            try {
                petManager.add(pet);
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
            petManager.save();
        }

        // Save again when the window is closed.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                petManager.save();
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Transactions", new TransactionPanel(txManager, "U001"));
        tabs.addTab("Budget & Savings", new PlaceholderPanel("Budget and savings pool", "PANG ZIXI"));
        tabs.addTab("Loan", new PlaceholderPanel("Loan and repayment schedule", "KOIT MAY JIA"));
        tabs.addTab("Simulator", new PlaceholderPanel("Repayment simulator", "KOIT MAY JIA"));
        tabs.addTab("My Pet", new PetPanel(pet, new PetTalker(ai), () -> petManager.save()));
        tabs.addTab("Repayment Advice", new AdvicePanel(new RepaymenCoach(ai), "U001"));
        tabs.addTab("Admin", new PlaceholderPanel("Admin tools", "YAO SHUXIN"));
        add(tabs);
    }
}