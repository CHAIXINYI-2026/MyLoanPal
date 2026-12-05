package myloanpal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.FlowLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Timer;
import javax.swing.JProgressBar;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.GridBagLayout;

/**
 * My Pet page - Mochi Pet Room.
 */
public class PetPanel extends JPanel {

    private Pet pet;
    private PetTalker talker;

    private PetAnimationPanel animationPanel;

    private final TransactionManager transactionManager;
    private final PetManager petManager;
    private final String userId;
    
    private JLabel monthlySpendingLabel =
        new JLabel("", SwingConstants.LEFT);

    private JProgressBar monthlyProgressBar =
            new JProgressBar(0, 100);
    private boolean monthlyOverBudget = false;

    private JLabel nameLabel =
            new JLabel("", SwingConstants.CENTER);

    private JLabel subtitleLabel =
            new JLabel("Your little companion is here for you",
                    SwingConstants.CENTER);

    private JProgressBar healthBar =
            new JProgressBar(0, Pet.MAX_HEALTH);

    private JProgressBar hungerBar =
            new JProgressBar(0, Pet.MAX_HUNGER);

    private JLabel healthValueLabel = new JLabel();
    private JLabel hungerValueLabel = new JLabel();

    private JLabel moodValueLabel =
            new JLabel("", SwingConstants.CENTER);

    private JLabel streakValueLabel =
            new JLabel("", SwingConstants.CENTER);

    private JLabel coinsValueLabel =
            new JLabel("", SwingConstants.CENTER);

    private JLabel statusLabel =
            new JLabel("", SwingConstants.CENTER);

    private JTextArea chatArea = new JTextArea(5, 40);

    private JLabel speechLabel =
            new JLabel("", SwingConstants.CENTER);

    private JPanel speechCard;

    private Timer speechTimer;
    private Timer hungerTimer;

    private JButton talkButton = new JButton("Talk to Mochi");
    private JButton playButton = new JButton("Play with Mochi");
    private JButton feedButton = new JButton("Feed Mochi");
    // CoinShop
    private JLabel feedStockLabel = new JLabel("", SwingConstants.LEFT);
    private JButton buyFeedButton = new JButton("Buy 1 Feed · 5 Coins");

    // Daily Check-in
    private JButton checkInButton =
            new JButton("Check In +10 Coins");
    
    private YearMonth rewardMonth =
        YearMonth.now().minusMonths(1);

    private JLabel missionStatusLabel =
            new JLabel("", SwingConstants.LEFT);

    private JButton claimMonthlyButton =
            new JButton("Claim +20 Coins");

    private JLabel rewardCoinsLabel =
            new JLabel("", SwingConstants.LEFT);

    private Runnable onChange;

    private final Color PAGE_BG =
            new Color(238, 246, 238);

    private final Color CARD_WHITE =
            Color.WHITE;

    private final Color MINT =
            new Color(180, 211, 187);

    private final Color MINT_DARK =
            new Color(91, 132, 103);

    private final Color MINT_PALE =
            new Color(232, 242, 233);

    private final Color TEXT_DARK =
            new Color(65, 83, 72);

    private final Color TEXT_MUTED =
            new Color(130, 147, 136);

    private final Color BORDER =
            new Color(211, 226, 214);

    private final Color GOLD_PALE =
            new Color(250, 244, 225);

    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MMMM yyyy", Locale.ENGLISH);

    public PetPanel(
            Pet pet,
            PetTalker talker,
            Runnable onChange,
            TransactionManager transactionManager,
            PetManager petManager,
            String userId) {

        this.pet = pet;
        this.talker = talker;
        this.onChange = onChange;
        this.transactionManager = transactionManager;
        this.petManager = petManager;
        this.userId = userId;

        animationPanel = new PetAnimationPanel(pet);

        setLayout(new BorderLayout());
        setBackground(PAGE_BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        18, 22, 18, 22));

       
JPanel page = new JPanel();

page.setOpaque(false);

page.setLayout(
        new BoxLayout(page, BoxLayout.Y_AXIS));

// 1. Hero Card
page.add(createHeroCard());
page.add(Box.createVerticalStrut(14));

// 2. Well-being Card
page.add(createStatusCard());
page.add(Box.createVerticalStrut(14));

// 3. Rewards Card
page.add(createRewardsCard());
page.add(Box.createVerticalStrut(14));

// 4. CoinShop
page.add(createCoinShopCard());
page.add(Box.createVerticalStrut(14));

// 5. Chat Card
page.add(createChatCard());


        

        JScrollPane pageScroll =
                new JScrollPane(page);

        pageScroll.setBorder(null);

        pageScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        pageScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        pageScroll.getVerticalScrollBar()
                .setUnitIncrement(18);

        pageScroll.getViewport().setOpaque(false);
        pageScroll.setOpaque(false);

        add(pageScroll, BorderLayout.CENTER);

        talkButton.addActionListener(e -> talk());
        playButton.addActionListener(e -> play());
        feedButton.addActionListener(e -> feed());
        buyFeedButton.addActionListener(e -> purchaseFeed());

        checkInButton.addActionListener(
                e -> checkIn());

        claimMonthlyButton.addActionListener(
                e -> claimMonthlyReward());

        refresh();

        showMessage(
                "Hi! I'm happy you're here. Let's make today a good day! ♡",
                "normal");

        // Hunger decreases by 1 every 60 seconds.
        hungerTimer = new Timer(60000, e -> {

            if (pet.getHunger() > 0) {

                pet.changeHunger(-1);

                refresh();

                if (onChange != null) {
                    onChange.run();
                }
            }
        });

        hungerTimer.start();
    }

    // --------------------------------------------------
    // HERO CARD
    // --------------------------------------------------

    private JPanel createHeroCard() {

        RoundedPanel hero =
                new RoundedPanel(
                        CARD_WHITE, BORDER, 22);

        hero.setLayout(new BorderLayout());

        hero.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 18, 20));

        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        hero.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 390));

        hero.setPreferredSize(
                new Dimension(900, 390));

        JLabel roomTag =
                new JLabel("  ✦  MY LITTLE PET ROOM  ✦  ");

        roomTag.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        roomTag.setForeground(MINT_DARK);

        roomTag.setHorizontalAlignment(
                SwingConstants.CENTER);

        nameLabel.setFont(
                new Font("SansSerif", Font.BOLD, 22));

        nameLabel.setForeground(TEXT_DARK);

        subtitleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        subtitleLabel.setForeground(TEXT_MUTED);

        speechCard = new RoundedPanel(
                new Color(247, 250, 247),
                BORDER,
                18);

        speechCard.setLayout(
                new BorderLayout());

        speechCard.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 10, 15));

        speechLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 13));

        speechLabel.setForeground(TEXT_DARK);

        speechLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        speechCard.add(
                speechLabel,
                BorderLayout.CENTER);

        JPanel center = new JPanel();

        center.setOpaque(false);

        center.setLayout(
                new BoxLayout(center, BoxLayout.Y_AXIS));

        roomTag.setAlignmentX(Component.CENTER_ALIGNMENT);
        animationPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        speechCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(roomTag);
        center.add(Box.createVerticalStrut(5));
        center.add(animationPanel);
        center.add(Box.createVerticalStrut(2));
        center.add(nameLabel);
        center.add(Box.createVerticalStrut(5));
        center.add(subtitleLabel);
        center.add(Box.createVerticalStrut(12));
        center.add(speechCard);

        hero.add(center, BorderLayout.CENTER);

        return hero;
    }

    // --------------------------------------------------
    // STATUS CARD
    // --------------------------------------------------

    private JPanel createStatusCard() {

        RoundedPanel card =
                new RoundedPanel(
                        CARD_WHITE, BORDER, 20);

        card.setLayout(
                new BorderLayout(8, 12));

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        17, 20, 17, 20));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 250));

        JLabel heading =
                new JLabel("MOCHI'S WELL-BEING");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        heading.setForeground(TEXT_DARK);

        styleProgressBar(healthBar, MINT);

        JPanel healthHeader =
                new JPanel(new BorderLayout());

        healthHeader.setOpaque(false);

        JLabel healthTitle =
                new JLabel("Health");

        healthTitle.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        healthTitle.setForeground(TEXT_DARK);

        healthValueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        healthValueLabel.setForeground(MINT_DARK);

        healthHeader.add(
                healthTitle, BorderLayout.WEST);

        healthHeader.add(
                healthValueLabel, BorderLayout.EAST);

        JPanel healthBlock =
                new JPanel(new BorderLayout(5, 7));

        healthBlock.setOpaque(false);

        healthBlock.add(
                healthHeader, BorderLayout.NORTH);

        healthBlock.add(
                healthBar, BorderLayout.CENTER);

        styleProgressBar(
                hungerBar,
                new Color(235, 190, 125));

        JPanel hungerHeader =
                new JPanel(new BorderLayout());

        hungerHeader.setOpaque(false);

        JLabel hungerTitle =
                new JLabel("Hunger");

        hungerTitle.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        hungerTitle.setForeground(TEXT_DARK);

        hungerValueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        hungerValueLabel.setForeground(
                new Color(177, 125, 49));

        hungerHeader.add(
                hungerTitle, BorderLayout.WEST);

        hungerHeader.add(
                hungerValueLabel, BorderLayout.EAST);

        JPanel hungerBlock =
                new JPanel(new BorderLayout(5, 7));

        hungerBlock.setOpaque(false);

        hungerBlock.add(
                hungerHeader, BorderLayout.NORTH);

        hungerBlock.add(
                hungerBar, BorderLayout.CENTER);

        // Mood, Streak and Coins
        JPanel miniCards =
                new JPanel(new GridLayout(1, 3, 12, 0));

        miniCards.setOpaque(false);

        miniCards.add(
                createMiniStatusCard(
                        "MOOD",
                        moodValueLabel,
                        MINT_PALE));

        miniCards.add(
                createMiniStatusCard(
                        "LOGGING STREAK",
                        streakValueLabel,
                        GOLD_PALE));

        miniCards.add(
                createMiniStatusCard(
                        "MOCHI COINS",
                        coinsValueLabel,
                        GOLD_PALE));

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        content.add(heading);
        content.add(Box.createVerticalStrut(12));

        content.add(healthBlock);
        content.add(Box.createVerticalStrut(12));

        content.add(hungerBlock);
        content.add(Box.createVerticalStrut(13));

        content.add(miniCards);
        content.add(Box.createVerticalStrut(8));

        statusLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        statusLabel.setForeground(TEXT_MUTED);

        statusLabel.setHorizontalAlignment(
                SwingConstants.LEFT);

        content.add(statusLabel);

        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // --------------------------------------------------
    // REWARDS CARD
    // --------------------------------------------------

   private JPanel createRewardsCard() {

        RoundedPanel card =
                new RoundedPanel(
                        CARD_WHITE, BORDER, 20);

        card.setLayout(
                new BorderLayout(10, 14));

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 20, 18, 20));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading =
                new JLabel("MOCHI'S REWARDS  ♡");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        heading.setForeground(TEXT_DARK);

        rewardCoinsLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        rewardCoinsLabel.setForeground(MINT_DARK);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(heading);
        top.add(Box.createVerticalStrut(5));
        top.add(rewardCoinsLabel);

        card.add(top, BorderLayout.NORTH);

        // 1. Daily Check-in 卡片（无内层多余边框，左右自然对齐）
        RoundedPanel dailyCard =
                new RoundedPanel(MINT_PALE, BORDER, 16);
        dailyCard.setLayout(new BorderLayout(20, 0));
        dailyCard.setBorder(
                BorderFactory.createEmptyBorder(16, 20, 16, 20));
        dailyCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dailyWords = new JPanel();
        dailyWords.setOpaque(false);
        dailyWords.setBorder(null);
        dailyWords.setLayout(new BoxLayout(dailyWords, BoxLayout.Y_AXIS));

        JLabel dailyTitle = new JLabel("Daily Check-in");
        dailyTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        dailyTitle.setForeground(TEXT_DARK);

        JLabel dailyReward = new JLabel("+10 Coins · Once per day");
        dailyReward.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dailyReward.setForeground(MINT_DARK);

        dailyWords.add(dailyTitle);
        dailyWords.add(Box.createVerticalStrut(4));
        dailyWords.add(dailyReward);

        styleActionButton(checkInButton, true);

        JPanel dailyButtonWrap = new JPanel(new GridBagLayout());
        dailyButtonWrap.setOpaque(false);
        dailyButtonWrap.setBorder(null);
        dailyButtonWrap.add(checkInButton);

        dailyCard.add(dailyWords, BorderLayout.CENTER);
        dailyCard.add(dailyButtonWrap, BorderLayout.EAST);

        // 2. Monthly Budget Mission 卡片（无内层多余边框）
        RoundedPanel monthlyCard =
                new RoundedPanel(GOLD_PALE, BORDER, 16);
        monthlyCard.setLayout(new BorderLayout(20, 0));
        monthlyCard.setBorder(
                BorderFactory.createEmptyBorder(16, 20, 16, 20));
        monthlyCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel monthlyInfo = new JPanel();
        monthlyInfo.setOpaque(false);
        monthlyInfo.setBorder(null);
        monthlyInfo.setLayout(new BoxLayout(monthlyInfo, BoxLayout.Y_AXIS));
        monthlyInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel monthlyTitle = new JLabel("Monthly Budget Mission");
        monthlyTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        monthlyTitle.setForeground(TEXT_DARK);

        JLabel monthlyReward = new JLabel("+20 Coins · Stay within your budget");
        monthlyReward.setFont(new Font("SansSerif", Font.PLAIN, 12));
        monthlyReward.setForeground(new Color(150, 120, 65));

        monthlySpendingLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        monthlySpendingLabel.setForeground(TEXT_DARK);

        monthlyProgressBar.setStringPainted(true);
        monthlyProgressBar.setBorderPainted(false);
        monthlyProgressBar.setBackground(new Color(235, 226, 200));
        monthlyProgressBar.setForeground(Color.WHITE);
        monthlyProgressBar.setPreferredSize(new Dimension(450, 18));
        monthlyProgressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        monthlyProgressBar.setMinimumSize(new Dimension(100, 18));

        monthlyProgressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int width = progressBar.getWidth();
                int height = progressBar.getHeight();

                g2.setColor(progressBar.getBackground());
                g2.fillRoundRect(0, 0, width, height, height, height);

                int amount = (int) (width * progressBar.getPercentComplete());
                if (monthlyOverBudget) {
                    g2.setColor(new Color(220, 70, 70));
                } else {
                    g2.setColor(MINT_DARK);
                }
                if (amount > 0) {
                    g2.fillRoundRect(0, 0, amount, height, height, height);
                }

                String text = progressBar.getString();
                if (text != null && !text.isEmpty()) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    int textX = (width - fm.stringWidth(text)) / 2;
                    int textY = (height - fm.getHeight()) / 2 + fm.getAscent();
                    g2.setColor(amount > width / 2 ? Color.WHITE : TEXT_DARK);
                    g2.drawString(text, textX, textY);
                }

                g2.dispose();
            }
        });

        missionStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        missionStatusLabel.setForeground(TEXT_DARK);
        missionStatusLabel.setText(" ");

        monthlyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        monthlyReward.setAlignmentX(Component.LEFT_ALIGNMENT);
        monthlySpendingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        monthlyProgressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        missionStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        monthlyInfo.add(monthlyTitle);
        monthlyInfo.add(Box.createVerticalStrut(4));
        monthlyInfo.add(monthlyReward);
        monthlyInfo.add(Box.createVerticalStrut(8));
        monthlyInfo.add(monthlySpendingLabel);
        monthlyInfo.add(Box.createVerticalStrut(6));
        monthlyInfo.add(monthlyProgressBar);
        monthlyInfo.add(Box.createVerticalStrut(8));
        monthlyInfo.add(missionStatusLabel);

        styleActionButton(claimMonthlyButton, true);

        JPanel monthlyButtonWrap = new JPanel(new GridBagLayout());
        monthlyButtonWrap.setOpaque(false);
        monthlyButtonWrap.setBorder(null);
        monthlyButtonWrap.add(claimMonthlyButton);

        monthlyCard.add(monthlyInfo, BorderLayout.CENTER);
        monthlyCard.add(monthlyButtonWrap, BorderLayout.EAST);

        dailyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        monthlyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(dailyCard);
        content.add(Box.createVerticalStrut(12));
        content.add(monthlyCard);

        card.add(content, BorderLayout.CENTER);

        return card;
    }
    
    private String getRewardMonthKey() {

    return rewardMonth.toString();
}

    // --------------------------------------------------
    // MONTHLY REWARD LOGIC
    // --------------------------------------------------


    private double getMonthlyBudget() {

    if (transactionManager == null) {
        return 0.0;
    }

    return transactionManager.getMonthlyBudgetTotal(
            userId, getRewardMonthKey());
}
    private double getMonthlyExpenses(String monthKey) {

        if (transactionManager == null) {
            return 0.0;
        }

        Transaction[] transactions =
                transactionManager.getTransactionsByUser(userId);

        double total = 0.0;

        for (int i = 0; i < transactions.length; i++) {

            Transaction tx = transactions[i];

            if (tx instanceof Expense
                    && tx.getDate() != null
                    && tx.getDate().startsWith(monthKey)) {

                total += tx.getAmount();
            }
        }

        return total;
    }

    
private void refreshMonthlyMission() {
    String monthKey = getRewardMonthKey();

    if (monthKey.isEmpty()) {
        missionStatusLabel.setText("No completed month available yet.");
        monthlySpendingLabel.setText("No data available");
        monthlyProgressBar.setValue(0);
        monthlyProgressBar.setString("0%");
        claimMonthlyButton.setEnabled(false);
        return;
    }

    if (transactionManager == null || petManager == null) {
        missionStatusLabel.setText("Monthly mission is unavailable.");
        monthlySpendingLabel.setText("No data available");
        monthlyProgressBar.setValue(0);
        monthlyProgressBar.setString("0%");
        claimMonthlyButton.setEnabled(false);
        return;
    }

    YearMonth selectedMonth = YearMonth.parse(monthKey);

    if (!selectedMonth.isBefore(YearMonth.now())) {
        missionStatusLabel.setText(
                "Complete this month first! Come back next month.");
        monthlySpendingLabel.setText("Waiting for month to finish");
        monthlyProgressBar.setValue(0);
        monthlyProgressBar.setString("0%");
        claimMonthlyButton.setEnabled(false);
        return;
    }

    double budget = getMonthlyBudget();
    double spent = getMonthlyExpenses(monthKey);

    if (budget <= 0) {
        missionStatusLabel.setText("No Budget Set");
        monthlySpendingLabel.setText("No budget available");
        monthlyProgressBar.setValue(0);
        monthlyOverBudget = false;
        monthlyProgressBar.setString("0%");
        claimMonthlyButton.setEnabled(false);
        return;
    }

    int percentage = (int) Math.round(
            (spent / budget) * 100);

    monthlySpendingLabel.setText(
            String.format(
                    Locale.US,
                    "RM%.2f / RM%.2f",
                    spent, budget));

    monthlyProgressBar.setValue(
        Math.min(percentage, 100));

    monthlyProgressBar.setString(
            percentage + "%");

   monthlyOverBudget = spent > budget;

monthlyProgressBar.repaint();

System.out.println(
    "Progress UI: " + monthlyProgressBar.getUI().getClass().getName()
);

System.out.println(
    "Progress color: " + monthlyProgressBar.getForeground()
);

    if (pet.hasClaimedBudgetReward(monthKey)) {
        missionStatusLabel.setText(
                "Already claimed this month's reward! ♡");
        claimMonthlyButton.setEnabled(false);
        return;
    }

    if (spent > budget) {
        missionStatusLabel.setText(
                String.format(
                        Locale.US,
                        "Over budget by RM%.2f",
                        spent - budget));
        claimMonthlyButton.setEnabled(false);
        return;
    }

    missionStatusLabel.setText(
            "Mission completed! You can claim 20 Coins! ♡");
    claimMonthlyButton.setEnabled(true);
}


    private void claimMonthlyReward() {

        String monthKey = getRewardMonthKey();

        if (monthKey.isEmpty()) {
            return;
        }

        YearMonth selectedMonth =
                YearMonth.parse(monthKey);

        if (!selectedMonth.isBefore(YearMonth.now())) {

            showMessage(
                    "You can only claim rewards for completed months.",
                    "warning");

            return;
        }

        double budget = getMonthlyBudget();

        double spent =
                getMonthlyExpenses(monthKey);

        if (budget <= 0 || spent > budget) {

            refreshMonthlyMission();

            showMessage(
                    "You have not completed this mission yet.",
                    "warning");

            return;
        }

        if (pet.claimBudgetReward(monthKey)) {

            petManager.save();

            showMessage(
                    "Yay! Mochi received 20 Coins! ♡",
                    "happy");

            chatArea.setText(
                    pet.getName()
                    + ": Monthly Budget Mission completed!\n\n"
                    + "Mochi received +20 Coins! ♡");

            refresh();

            if (onChange != null) {
                onChange.run();
            }

        } else {

            refreshMonthlyMission();

            showMessage(
                    "You have already claimed this reward!",
                    "warning");
        }
    }

    // --------------------------------------------------
    // CHAT CARD
    // --------------------------------------------------

    private JPanel createChatCard() {

        RoundedPanel card =
                new RoundedPanel(
                        CARD_WHITE, BORDER, 20);

        card.setLayout(
                new BorderLayout(10, 12));

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 20, 17, 20));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading =
                new JPanel(new BorderLayout());

        heading.setOpaque(false);

        JLabel title =
                new JLabel("A LITTLE CHAT WITH MOCHI");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 13));

        title.setForeground(TEXT_DARK);

        JLabel hint =
                new JLabel(
                        "Talk, play or feed to brighten the day");

        hint.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        hint.setForeground(TEXT_MUTED);

        heading.add(title, BorderLayout.NORTH);
        heading.add(hint, BorderLayout.SOUTH);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        chatArea.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        chatArea.setForeground(TEXT_DARK);

        chatArea.setBackground(
                new Color(247, 250, 247));

        chatArea.setText(
                "Mochi: Hi! I'm happy you're here. Let's make today a good day! ♡");

        chatArea.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 14, 12, 14));

        chatArea.setFocusable(false);

        JScrollPane chatScroll =
                new JScrollPane(chatArea);

        chatScroll.setBorder(
                BorderFactory.createLineBorder(BORDER));

        chatScroll.getViewport().setBackground(
                chatArea.getBackground());

        chatScroll.setPreferredSize(
                new Dimension(700, 125));

        chatScroll.getVerticalScrollBar()
                .setUnitIncrement(12);

        styleActionButton(talkButton, true);
        styleActionButton(playButton, false);
        styleActionButton(feedButton, false);

        // Only 3 buttons remain in Chat.
        JPanel buttons =
                new JPanel(new GridLayout(1, 3, 12, 8));

        buttons.setOpaque(false);

        buttons.add(talkButton);
        buttons.add(playButton);
        buttons.add(feedButton);

        JPanel chatContent =
                new JPanel(new BorderLayout(8, 10));

        chatContent.setOpaque(false);

        chatContent.add(
                heading, BorderLayout.NORTH);

        chatContent.add(
                chatScroll, BorderLayout.CENTER);

        chatContent.add(
                buttons, BorderLayout.SOUTH);

        card.add(
                chatContent, BorderLayout.CENTER);

        return card;
    }
    // --------------------------------------------------
    // BUTTON STYLE
    // --------------------------------------------------


       
    private void styleActionButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(165, 38));
        button.setMinimumSize(new Dimension(165, 38));
        button.setMaximumSize(new Dimension(165, 38));

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, javax.swing.JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor;
                Color textColor;

                if (!b.isEnabled()) {
                    // 不可点击状态：柔和淡灰绿底 + 灰绿字（不再是刺眼白框）
                    bgColor = new Color(214, 223, 216);
                    textColor = new Color(115, 132, 120);
                } else if (primary) {
                    // 主按钮可点击状态：深薄荷绿实心圆角 + 白字
                    bgColor = MINT_DARK;
                    textColor = Color.WHITE;
                } else {
                    // 次按钮可点击状态：浅薄荷绿底 + 深绿字
                    bgColor = MINT_PALE;
                    textColor = MINT_DARK;
                }

                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 12, 12);

                // 手动居中绘制文字，完全绕开 Windows 默认禁用态重影
                g2.setFont(b.getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                String text = b.getText();
                int x = (b.getWidth() - fm.stringWidth(text)) / 2;
                int y = (b.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(textColor);
                g2.drawString(text, x, y);

                g2.dispose();
            }
        });
    }
    
    // --------------------------------------------------
    // PROGRESS BAR
    // --------------------------------------------------

    private void styleProgressBar(
            JProgressBar bar, Color foreground) {

        bar.setStringPainted(false);
        bar.setBorderPainted(false);

        bar.setBackground(
                new Color(241, 246, 241));

        bar.setForeground(foreground);

        bar.setPreferredSize(
                new Dimension(300, 15));

        bar.setUI(new BasicProgressBarUI() {

            @Override
            protected void paintDeterminate(
                    Graphics g,
                    javax.swing.JComponent c) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Insets b = progressBar.getInsets();

                int width =
                        progressBar.getWidth()
                        - b.left - b.right;

                int height =
                        progressBar.getHeight()
                        - b.top - b.bottom;

                g2.setColor(
                        progressBar.getBackground());

                g2.fillRoundRect(
                        b.left, b.top,
                        width, height,
                        height, height);

                int amount = (int) (
                        width * progressBar.getPercentComplete());

                g2.setColor(
                        progressBar.getForeground());

                g2.fillRoundRect(
                        b.left, b.top,
                        amount, height,
                        height, height);

                g2.dispose();
            }
        });
    }

    // --------------------------------------------------
    // MINI STATUS CARD
    // --------------------------------------------------

    private JPanel createMiniStatusCard(
            String title,
            JLabel value,
            Color bg) {

        RoundedPanel mini =
                new RoundedPanel(bg, bg, 15);

        mini.setLayout(
                new BorderLayout(4, 5));

        mini.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 13, 10, 13));

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 10));

        titleLabel.setForeground(TEXT_MUTED);

        value.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        value.setForeground(TEXT_DARK);

        mini.add(
                titleLabel, BorderLayout.NORTH);

        mini.add(
                value, BorderLayout.CENTER);

        return mini;
    }

    // --------------------------------------------------
    // SPEECH MESSAGE
    // --------------------------------------------------

    private void showMessage(
            String message, String type) {

        if (speechTimer != null) {
            speechTimer.stop();
        }

        speechLabel.setText(
                "<html><div style='text-align:center;width:320px;'>"
                + message
                + "</div></html>");

        if (type.equals("happy")) {

            speechCard.setBackground(
                    new Color(241, 248, 239));

            speechLabel.setForeground(MINT_DARK);

        } else if (type.equals("warning")) {

            speechCard.setBackground(
                    new Color(255, 247, 231));

            speechLabel.setForeground(
                    new Color(177, 125, 49));

        } else {

            speechCard.setBackground(
                    new Color(247, 250, 247));

            speechLabel.setForeground(TEXT_DARK);
        }

        speechCard.repaint();

        speechTimer = new Timer(5000, e -> {

            speechLabel.setText(
                    "<html><div style='text-align:center;width:320px;'>"
                    + "♡ I'm here with you!"
                    + "</div></html>");

            speechCard.setBackground(
                    new Color(247, 250, 247));

            speechLabel.setForeground(TEXT_DARK);

            speechCard.repaint();
        });

        speechTimer.setRepeats(false);
        speechTimer.start();
    }

    // --------------------------------------------------
    // REFRESH
    // --------------------------------------------------

    public void refresh() {

        String mood = pet.getMood();

        animationPanel.setMood(mood);
        animationPanel.setHunger(pet.getHunger());

        if (mood.equals("HAPPY")) {

            healthBar.setForeground(
                    new Color(180, 211, 187));

            subtitleLabel.setText(
                    "Mochi is feeling lovely today!");

            moodValueLabel.setForeground(
                    new Color(75, 135, 91));

        } else if (mood.equals("OKAY")) {

            healthBar.setForeground(
                    new Color(230, 190, 112));

            subtitleLabel.setText(
                    "A little care will make Mochi feel better");

            moodValueLabel.setForeground(
                    new Color(177, 125, 49));

        } else {

            healthBar.setForeground(
                    new Color(220, 143, 137));

            subtitleLabel.setText(
                    "Mochi needs some extra care and rest");

            moodValueLabel.setForeground(
                    new Color(190, 103, 98));
        }

        nameLabel.setText(
                pet.getName()
                + "  ·  "
                + pet.getPetType());

        healthBar.setValue(
                pet.getHealth());

        healthValueLabel.setText(
                pet.getHealth()
                + " / "
                + Pet.MAX_HEALTH);

        hungerBar.setValue(
                pet.getHunger());

        hungerValueLabel.setText(
                pet.getHunger()
                + " / "
                + Pet.MAX_HUNGER);

        moodValueLabel.setText(mood);

        streakValueLabel.setText(
                pet.getStreakDays() + " day(s)");

        coinsValueLabel.setText(String.valueOf(pet.getCoins()));
        // Update CoinShop
feedStockLabel.setText(
        "Feed Inventory: " + pet.getFeeds());

buyFeedButton.setEnabled(
        pet.getCoins() >= Pet.FEED_PRICE);

// Update Feed button
if (pet.getFeeds() > 0) {
    feedButton.setText(
            "Feed Mochi (" + pet.getFeeds() + ")");
} else {
    feedButton.setText("No Feed Available");
}

feedButton.setEnabled(
        pet.getFeeds() > 0
        && !pet.isInRecovery());
        coinsValueLabel.setIcon(new CoinIcon(16));
        coinsValueLabel.setIconTextGap(6);

        rewardCoinsLabel.setText("Your balance: " + pet.getCoins() + " Coins");
        rewardCoinsLabel.setIcon(new CoinIcon(15));
        rewardCoinsLabel.setIconTextGap(6);
        rewardCoinsLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        if (pet.isInRecovery()) {

            statusLabel.setText(
                    "♡ Recovery mode: make 3 on-time loan payments in a row to help Mochi heal.");

            statusLabel.setForeground(
                    new Color(190, 103, 98));

        } else if (pet.isFull()) {

            statusLabel.setText(
                    "♡ Mochi is full! No more food needed right now.");

            statusLabel.setForeground(MINT_DARK);

        } else if (pet.hasNewLook()) {

            statusLabel.setText(
                    "✦ New look unlocked! Your 7-day logging streak reward is ready.");

            statusLabel.setForeground(MINT_DARK);

        } else {

            int remaining =
                    7 - pet.getStreakDays();

            if (remaining < 0) {
                remaining = 0;
            }

            statusLabel.setText(
                    "Keep your daily logging streak to unlock a new look ("
                    + remaining + " day(s) to go).");

            statusLabel.setForeground(TEXT_MUTED);
        }

        // Daily Check-in button
        if (pet.canCheckInToday()) {

            checkInButton.setText(
                    "Check In +10 Coins");

            checkInButton.setEnabled(true);

        } else {

            checkInButton.setText(
                    "Already Checked In");

            checkInButton.setEnabled(false);
        }

        // Update monthly mission
        refreshMonthlyMission();
    }

    // --------------------------------------------------
    // TALK
    // --------------------------------------------------

    private void talk() {

        talkButton.setEnabled(false);

        chatArea.setText(
                pet.getName()
                + " is thinking...\n\n"
                + "♡ Mochi is preparing a little message for you.");

        showMessage(
                "Hmm... let me think of something! ♡",
                "normal");

        AIRunner.run(
                () -> talker.talkDaily(pet),
                reply -> {

                    String source =
                            talker.lastReplyWasAI()
                            ? "AI reply"
                            : "offline mode: preset line";

                    chatArea.setText(
                            pet.getName()
                            + " says:\n\n"
                            + reply
                            + "\n\n("
                            + source
                            + ")");

                    showMessage(reply, "happy");

                    animationPanel.playHappy();

                    talkButton.setEnabled(true);

                    refresh();
                });
    }

    // --------------------------------------------------
    // PLAY
    // --------------------------------------------------

    private void play() {

        try {

            pet.playWith();

            animationPanel.playHappy();

            String message =
                    "That was fun! Thank you for playing with me! ♡";

            chatArea.setText(
                    pet.getName() + ": " + message);

            showMessage(message, "happy");

            refresh();

            if (onChange != null) {
                onChange.run();
            }

        } catch (PetInRecoveryException e) {

            String message =
                    "I need some care first... Please help me recover! ♡";

            chatArea.setText(
                    pet.getName() + ": " + message);

            showMessage(message, "warning");
        }
    }

    // --------------------------------------------------
    // FEED
    // --------------------------------------------------

   
private void feed() {

    if (pet.isInRecovery()) {

        String message =
                "I need some care first... Make 3 on-time loan payments to help me heal. ♡";

        chatArea.setText(
                pet.getName() + ": " + message);

        showMessage(message, "warning");

        return;
    }

    if (pet.isFull()) {

        String message =
                "I'm already full! Thank you for caring about me. ♡";

        chatArea.setText(
                pet.getName() + ": " + message);

        showMessage(message, "warning");

        return;
    }

    if (pet.getFeeds() <= 0) {

        String message =
                "I'm hungry! Please buy some Feed from my CoinShop. ♡";

        chatArea.setText(
                pet.getName() + ": " + message);

        showMessage(message, "warning");

        return;
    }

    if (pet.feed()) {

        animationPanel.playFeed();

        String message =
                "Yummy! Thank you for feeding me! ♡";

        chatArea.setText(
                pet.getName()
                + ": "
                + message
                + "\n\nHunger +20"
                + "\nFeed -1");

        showMessage(
                "Yummy! +20 Hunger ♡",
                "happy");

        if (petManager != null) {
            petManager.save();
        }

        refresh();

        if (onChange != null) {
            onChange.run();
        }
    }
}

    // --------------------------------------------------
    // DAILY CHECK-IN
    // --------------------------------------------------

    private void checkIn() {

        if (pet.claimDailyCheckIn()) {

            String message =
                    "Thank you for checking in! Here are 10 Coins! ♡";

            chatArea.setText(
                    pet.getName() + ": " + message);

            showMessage(
                    "Daily Check-in completed! +10 Coins!",
                    "happy");

            refresh();

            if (onChange != null) {
                onChange.run();
            }

        } else {

            String message =
                    "You have already checked in today! Come back tomorrow! ♡";

            chatArea.setText(
                    pet.getName() + ": " + message);

            showMessage(
                    "You already collected today's reward! ♡",
                    "warning");
        }
    }

    // --------------------------------------------------
    // ROUNDED CARD
    // --------------------------------------------------

    private static class RoundedPanel extends JPanel {

        private Color fill;
        private Color outline;
        private int arc;

        RoundedPanel(
                Color fill,
                Color outline,
                int arc) {

            this.fill = fill;
            this.outline = outline;
            this.arc = arc;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(fill);

            g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    arc, arc);

            g2.setColor(outline);

            g2.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    arc, arc);

            g2.dispose();

            super.paintComponent(g);
        }
    }
    
    private static class CoinIcon implements javax.swing.Icon {

        private final int size;

        CoinIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(214, 152, 42));
            g2.fillOval(x, y, size, size);

            g2.setColor(new Color(248, 198, 72));
            g2.fillOval(x + 1, y + 1, size - 2, size - 2);

            g2.setColor(new Color(255, 226, 130));
            g2.drawOval(x + 2, y + 2, size - 5, size - 5);

            g2.setColor(new Color(196, 134, 28));
            int cx = x + size / 2;
            g2.fillRect(cx - 1, y + 4, 2, size - 8);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
    
    
// --------------------------------------------------
// COIN SHOP
// --------------------------------------------------

private JPanel createCoinShopCard() {

    RoundedPanel card =
            new RoundedPanel(CARD_WHITE, BORDER, 20);

    card.setLayout(new BorderLayout(10, 12));

    card.setBorder(
            BorderFactory.createEmptyBorder(
                    18, 20, 18, 20));

    card.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel heading = new JLabel("MOCHI'S COIN SHOP  ♡");

    heading.setFont(
            new Font("SansSerif", Font.BOLD, 15));

    heading.setForeground(TEXT_DARK);

    JLabel description =
            new JLabel("Exchange your Coins for food!");

    description.setFont(
            new Font("SansSerif", Font.PLAIN, 12));

    description.setForeground(TEXT_MUTED);

    JPanel top = new JPanel();

    top.setOpaque(false);

    top.setLayout(
            new BoxLayout(top, BoxLayout.Y_AXIS));

    top.add(heading);
    top.add(Box.createVerticalStrut(5));
    top.add(description);

    card.add(top, BorderLayout.NORTH);

    RoundedPanel shopContent =
            new RoundedPanel(MINT_PALE, BORDER, 16);

    shopContent.setLayout(new BorderLayout(12, 0));

    shopContent.setBorder(
            BorderFactory.createEmptyBorder(
                    15, 18, 15, 18));

    JPanel info = new JPanel();

    info.setOpaque(false);

    info.setLayout(
            new BoxLayout(info, BoxLayout.Y_AXIS));

    JLabel feedTitle = new JLabel("🐟 Mochi's Feed");

    feedTitle.setFont(
            new Font("SansSerif", Font.BOLD, 14));

    feedTitle.setForeground(TEXT_DARK);

    feedStockLabel.setFont(
            new Font("SansSerif", Font.BOLD, 13));

    feedStockLabel.setForeground(MINT_DARK);

    JLabel priceLabel =
            new JLabel("Price: 5 Coins / 1 Feed");

    priceLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12));

    priceLabel.setForeground(TEXT_MUTED);

    info.add(feedTitle);
    info.add(Box.createVerticalStrut(5));
    info.add(feedStockLabel);
    info.add(Box.createVerticalStrut(4));
    info.add(priceLabel);

    styleActionButton(buyFeedButton, true);

    JPanel buttonWrap =
            new JPanel(new GridBagLayout());

    buttonWrap.setOpaque(false);

    buttonWrap.add(buyFeedButton);

    shopContent.add(info, BorderLayout.CENTER);
    shopContent.add(buttonWrap, BorderLayout.EAST);

    card.add(shopContent, BorderLayout.CENTER);

    return card;
}

// --------------------------------------------------
// BUY FEED
// --------------------------------------------------

private void purchaseFeed() {

    if (pet.getCoins() < Pet.FEED_PRICE) {

        String message =
                "Not enough Coins! You need 5 Coins to buy 1 Feed. ♡";

        chatArea.setText(
                pet.getName() + ": " + message);

        showMessage(message, "warning");

        return;
    }

    if (pet.buyFeed()) {

        if (petManager != null) {
            petManager.save();
        }

        String message =
                "Thank you! Mochi received 1 Feed! ♡";

        chatArea.setText(
                pet.getName()
                + ": "
                + message
                + "\n\n-5 Coins"
                + "\n+1 Feed");

        showMessage(
                "Purchase successful! +1 Feed ♡",
                "happy");

        refresh();

        if (onChange != null) {
            onChange.run();
        }

    } else {

        showMessage(
                "Unable to purchase Feed.",
                "warning");
    }
}

}