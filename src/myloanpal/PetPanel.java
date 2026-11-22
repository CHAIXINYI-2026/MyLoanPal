package myloanpal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * The "My Pet" page: shows the pet's face, health and mood, and lets the
 * student talk to it. The reply comes from the AI, or from preset lines offline.
 */
public class PetPanel extends JPanel {
    private Pet pet;
    private PetTalker talker;

    private JLabel faceLabel = new JLabel("", SwingConstants.CENTER);
    private JLabel nameLabel = new JLabel("", SwingConstants.CENTER);
    private JProgressBar healthBar = new JProgressBar(0, Pet.MAX_HEALTH);
    private JLabel moodLabel = new JLabel();
    private JLabel streakLabel = new JLabel();
    private JLabel statusLabel = new JLabel();
    private JTextArea chatArea = new JTextArea(6, 40);
    private JButton talkButton = new JButton("Talk to my pet");

    public PetPanel(Pet pet, PetTalker talker) {
        this.pet = pet;
        this.talker = talker;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        faceLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 44));
        nameLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(faceLabel);
        top.add(nameLabel);
        add(top, BorderLayout.NORTH);

        healthBar.setStringPainted(true);
        JPanel info = new JPanel(new GridLayout(4, 1, 5, 5));
        info.add(healthBar);
        info.add(moodLabel);
        info.add(streakLabel);
        info.add(statusLabel);
        add(info, BorderLayout.CENTER);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        bottom.add(talkButton, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        talkButton.addActionListener(e -> talk());
        refresh();
    }

    /** Updates every label from the pet's current state. */
    public void refresh() {
        faceLabel.setText(pet.getAsciiFace());
        nameLabel.setText(pet.getName() + " (" + pet.getPetType() + ")");
        healthBar.setValue(pet.getHealth());
        healthBar.setString("Health " + pet.getHealth() + "/" + Pet.MAX_HEALTH);
        moodLabel.setText("Mood: " + pet.getMood());
        streakLabel.setText("Logging streak: " + pet.getStreakDays() + " day(s)");

        String status = "";
        if (pet.isInRecovery()) {
            status = "RECOVERY: make 3 on-time payments in a row to heal.";
        } else if (pet.hasNewLook()) {
            status = "Unlocked: new look (7-day logging streak)!";
        }
        statusLabel.setText(status);
    }

    /** Asks the pet to speak, without freezing the window. */
    private void talk() {
        talkButton.setEnabled(false);
        chatArea.setText(pet.getName() + " is thinking...");
        AIRunner.run(() -> talker.talkDaily(pet), reply -> {
            String source = talker.lastReplyWasAI() ? "AI reply" : "offline mode: preset line";
            chatArea.setText(pet.getName() + " says: " + reply + "\n(" + source + ")");
            talkButton.setEnabled(true);
            refresh();
        });
    }
}