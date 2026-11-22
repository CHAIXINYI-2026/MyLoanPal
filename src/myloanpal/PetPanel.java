package myloanpal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * The "My Pet" page: shows the pet's face, health and mood, and lets the
 * student talk or play with it. A reply comes from the AI, or from preset lines offline.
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
    private JButton playButton = new JButton("Play with my pet");
    private Runnable onChange;

    public PetPanel(Pet pet, PetTalker talker, Runnable onChange) {
        this.pet = pet;
        this.talker = talker;
        this.onChange = onChange;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // top: face and name
        faceLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 48));
        nameLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(faceLabel);
        top.add(nameLabel);

        // middle: health, mood, streak, status
        Font infoFont = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
        moodLabel.setFont(infoFont);
        streakLabel.setFont(infoFont);
        statusLabel.setFont(infoFont);
        healthBar.setStringPainted(true);
        JPanel info = new JPanel(new GridLayout(4, 1, 5, 8));
        info.add(healthBar);
        info.add(moodLabel);
        info.add(streakLabel);
        info.add(statusLabel);

        JPanel upper = new JPanel(new BorderLayout(5, 15));
        upper.add(top, BorderLayout.NORTH);
        upper.add(info, BorderLayout.CENTER);
        add(upper, BorderLayout.NORTH);

        // bottom: chat box and buttons
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        chatArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createTitledBorder("Chat"));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 10));
        buttons.add(talkButton);
        buttons.add(playButton);

        JPanel bottom = new JPanel(new BorderLayout(5, 10));
        bottom.add(chatScroll, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.CENTER);

        talkButton.addActionListener(e -> talk());
        playButton.addActionListener(e -> play());
        refresh();
    }

    /** Updates every label from the pet's current state. */
    public void refresh() {
        faceLabel.setText(pet.getAsciiFace());
        String mood = pet.getMood();
        if (mood.equals("HAPPY")) {
            faceLabel.setForeground(new Color(0x2E7D32));
        } else if (mood.equals("OKAY")) {
            faceLabel.setForeground(new Color(0xEF6C00));
        } else {
            faceLabel.setForeground(new Color(0xC62828));
        }
        nameLabel.setText(pet.getName() + " (" + pet.getPetType() + ")");
        healthBar.setValue(pet.getHealth());
        healthBar.setString("Health " + pet.getHealth() + "/" + Pet.MAX_HEALTH);
        moodLabel.setText("Mood: " + mood);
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

    /** Plays with the pet. A pet in recovery refuses, and the exception is shown as a message. */
    private void play() {
        try {
            pet.playWith();
            chatArea.setText(pet.getName() + " enjoyed playing with you!");
            refresh();
            onChange.run();//save the pet after it changes
        } catch (PetInRecoveryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Pet is resting",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}