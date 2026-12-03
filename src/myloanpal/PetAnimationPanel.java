
package myloanpal;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class PetAnimationPanel extends JPanel {

    private String petType;
    private String mood;

    private Image mochiImage;
    private Image mochiHappyImage;
    private Image mochiBlinkImage;
    private Image mochiHungryImage;
    private Image mochiSickImage;

    private int tick = 0;
    private int blinkTicks = 0;
    private int nextBlink = 30;
    private int happyTicks = 0;
    private int reactionTicks = 0;
    private int bodyTicks = 0;
    private int feetTicks = 0;
    private int hunger = 100;
    private int feedTicks = 0;

    private String reaction = "";
    private boolean headPetted = false;

    private Timer timer;

    public PetAnimationPanel(Pet pet) {

        petType = pet.getPetType();
        mood = pet.getMood();
        hunger = pet.getHunger();

        // Load original Mochi images
        mochiImage = loadImage(
                "/myloanpal/images/Mochi.png");

        mochiHappyImage = loadImage(
                "/myloanpal/images/Mochi_Happy_Closed_Eyes.png");

        mochiBlinkImage = loadImage(
                "/myloanpal/images/Mochi_Blink.png");

        // Load Hungry and Sick images
        mochiHungryImage = loadImage(
                "/myloanpal/images/Mochi_Hungry.png");

        mochiSickImage = loadImage(
                "/myloanpal/images/Mochi_Sick.png");

        setOpaque(false);

        setPreferredSize(new Dimension(320, 180));
        setMinimumSize(new Dimension(320, 180));
        setMaximumSize(new Dimension(320, 180));

        // Mouse interaction
        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                int x = getPetX(e.getX());
                int y = getPetY(e.getY());

                if (petType.equals("CAT")
                        && x >= 90 && x <= 235
                        && y >= 0 && y <= 115) {

                    headPetted = true;

                    reaction = "Meow~! ♥";
                    reactionTicks = 20;
                    happyTicks = 20;

                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                headPetted = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                handlePetClick(e.getX(), e.getY());
            }
        });

        // Animation timer
        timer = new Timer(100, e -> {

            tick++;

            if (blinkTicks > 0) {
                blinkTicks--;
            } else {
                nextBlink--;

                if (nextBlink <= 0) {
                    blinkTicks = 2;
                    nextBlink = 30 + (int) (Math.random() * 30);
                }
            }

            if (happyTicks > 0) happyTicks--;
            if (reactionTicks > 0) reactionTicks--;
            if (bodyTicks > 0) bodyTicks--;
            if (feetTicks > 0) feetTicks--;
            if (feedTicks > 0) feedTicks--;

            repaint();
        });

        timer.start();
    }

    // Load image
    private Image loadImage(String path) {

        java.net.URL url = getClass().getResource(path);

        if (url != null) {
            System.out.println("Image loaded: " + path);
            return new ImageIcon(url).getImage();
        }

        System.out.println("Image not found: " + path);
        return null;
    }

    // Convert mouse position
    private int getPetX(int mouseX) {

        double scale = Math.min(
                getWidth() / 320.0,
                getHeight() / 180.0);

        if (scale <= 0) return -1;

        double offsetX = (getWidth() - 320 * scale) / 2;

        return (int) ((mouseX - offsetX) / scale);
    }

    private int getPetY(int mouseY) {

        double scale = Math.min(
                getWidth() / 320.0,
                getHeight() / 180.0);

        if (scale <= 0) return -1;

        double offsetY = (getHeight() - 180 * scale) / 2;

        return (int) ((mouseY - offsetY) / scale);
    }

    // Body and feet interaction
    private void handlePetClick(int mouseX, int mouseY) {

        if (!petType.equals("CAT")) return;

        int x = getPetX(mouseX);
        int y = getPetY(mouseY);

        if (x >= 105 && x <= 220
                && y >= 140 && y <= 180) {

            reaction = "Eek! My paws!";
            reactionTicks = 20;
            feetTicks = 12;

        } else if (x >= 90 && x <= 235
                && y >= 0 && y <= 115) {

            return;

        } else if (x >= 100 && x <= 225
                && y >= 110 && y <= 170) {

            reaction = "Hehe! That tickles!";
            reactionTicks = 20;
            bodyTicks = 15;

        } else {
            return;
        }

        repaint();
    }

    // Update mood
    public void setMood(String mood) {
        this.mood = mood;
        repaint();
    }

    // Update hunger
    public void setHunger(int hunger) {

        this.hunger = hunger;

        if (this.hunger < 0) this.hunger = 0;
        if (this.hunger > 100) this.hunger = 100;

        repaint();
    }

    // Happy reaction
    public void playHappy() {
        happyTicks = 20;
        repaint();
    }

    // Feed animation
    public void playFeed() {

        feedTicks = 20;
        happyTicks = 20;

        reaction = "Yummy! Thank you! ♥";
        reactionTicks = 30;

        repaint();
    }

    // Choose Mochi image
    private Image getMochiExpression() {

        // 1. Sick
        if ("SICK".equals(mood)
                && mochiSickImage != null) {
            return mochiSickImage;
        }

        // 2. Hungry
        if (hunger < 30
                && mochiHungryImage != null) {
            return mochiHungryImage;
        }

        // 3. Being petted or happy reaction
        if ((headPetted || happyTicks > 0)
                && mochiHappyImage != null) {
            return mochiHappyImage;
        }

        // 4. Blinking
        if (blinkTicks > 0
                && mochiBlinkImage != null) {
            return mochiBlinkImage;
        }

        // 5. Normal
        return mochiImage;
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        double scale = Math.min(
                getWidth() / 320.0,
                getHeight() / 180.0);

        g2.translate(
                (getWidth() - 320 * scale) / 2,
                (getHeight() - 180 * scale) / 2);

        g2.scale(scale, scale);

        // Movement
        int move;

        if (hunger < 30) {
            move = (int) (Math.sin(tick * 0.05) * 1);
        } else if (hunger < 70) {
            move = (int) (Math.sin(tick * 0.08) * 2);
        } else {
            move = (int) (Math.sin(tick * 0.12) * 3);
        }

        // Body shaking
        int bodyMove = 0;

        if (bodyTicks > 0) {
            bodyMove = (int) (Math.sin(tick * 1.5) * 6);
        }

        // Feet jumping
        int feetMove = 0;

        if (feetTicks > 0) {
            feetMove = (int) (
                    Math.sin((12 - feetTicks) * Math.PI / 12) * -15);
        }

        // Feed movement
        int feedMove = 0;

        if (feedTicks > 0) {
            feedMove = (int) (Math.sin(tick * 0.8) * -5);
        }

        // Shadow
        g2.setColor(new Color(220, 230, 220));
        g2.fillOval(105, 158, 110, 13);

        // Draw pet
        if (petType.equals("CAT")) {

            Image currentImage = getMochiExpression();

            if (currentImage != null) {

                g2.drawImage(
                        currentImage,
                        70 + bodyMove,
                        move + feetMove + feedMove,
                        180,
                        180,
                        this);

            } else {
                drawCat(g2, move);
            }

        } else if (petType.equals("DOG")) {

            drawDog(g2, move);

        } else {

            drawTurtle(g2, move);
        }

        // Tired indicator
        if (hunger < 30 && reactionTicks <= 0) {

            g2.setColor(new Color(120, 150, 170));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("... ", 220, 65);
        }

        // Food animation
        if (feedTicks > 0) {

            g2.setFont(new Font("SansSerif", Font.BOLD, 24));
            g2.drawString("🍗", 225, 100);
        }

        // Happy hearts
        if (happyTicks > 0) {

            g2.setColor(new Color(240, 130, 145));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));

            g2.drawString("♥", 215, 55);
            g2.drawString("♥", 75, 75);
        }

        // Reaction message
        if (reactionTicks > 0) {

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));

            FontMetrics fm = g2.getFontMetrics();

            int bubbleWidth = fm.stringWidth(reaction) + 16;

            if (bubbleWidth > 190) {
                bubbleWidth = 190;
            }

            g2.setColor(Color.WHITE);

            g2.fillRoundRect(
                    5, 5, bubbleWidth, 25, 15, 15);

            g2.setColor(new Color(120, 90, 80));

            g2.drawString(reaction, 13, 21);
        }

        // Hunger message
        else if (hunger < 70 && tick % 80 < 40) {

            String message;

            if (hunger < 30) {
                message = "I'm hungry...";
            } else {
                message = "Feed me? ♥";
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));

            FontMetrics fm = g2.getFontMetrics();

            int bubbleWidth = fm.stringWidth(message) + 16;

            g2.setColor(new Color(255, 247, 231));

            g2.fillRoundRect(
                    5, 5, bubbleWidth, 25, 15, 15);

            g2.setColor(new Color(177, 125, 49));

            g2.drawString(message, 13, 21);
        }

        g2.dispose();
    }

    // CAT fallback
    private void drawCat(Graphics2D g, int move) {

        Color fur = new Color(242, 193, 145);
        Color outline = new Color(145, 100, 75);
        Color pink = new Color(245, 155, 165);

        Graphics2D tail = (Graphics2D) g.create();

        tail.rotate(
                Math.sin(tick * 0.12) * 0.15,
                195, 125 + move);

        tail.setColor(outline);
        tail.setStroke(new BasicStroke(
                17, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        tail.drawArc(175, 85 + move, 85, 85, 190, 150);

        tail.setColor(fur);
        tail.setStroke(new BasicStroke(
                12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        tail.drawArc(175, 85 + move, 85, 85, 190, 150);

        tail.dispose();

        // Body
        g.setColor(outline);
        g.fillOval(103, 100 + move, 116, 65);

        g.setPaint(new GradientPaint(
                120, 100 + move, new Color(255, 224, 185),
                180, 160 + move, fur));
        g.fillOval(106, 102 + move, 110, 59);

        // Feet
        g.setColor(outline);
        g.fillOval(119, 143 + move, 39, 22);
        g.fillOval(169, 143 + move, 39, 22);

        g.setColor(new Color(255, 218, 180));
        g.fillOval(122, 143 + move, 33, 18);
        g.fillOval(172, 143 + move, 33, 18);

        // Ears
        g.setColor(outline);
        g.fillRoundRect(105, 22 + move, 48, 65, 20, 20);
        g.fillRoundRect(166, 22 + move, 48, 65, 20, 20);

        // Head
        g.setColor(outline);
        g.fillOval(97, 35 + move, 125, 108);

        g.setPaint(new GradientPaint(
                115, 40 + move, new Color(255, 229, 195),
                195, 135 + move, fur));
        g.fillOval(101, 39 + move, 117, 100);

        // Inner ears
        g.setColor(pink);
        g.fillOval(119, 34 + move, 20, 38);
        g.fillOval(180, 34 + move, 20, 38);

        // Forehead markings
        g.setColor(new Color(190, 135, 95));
        g.setStroke(new BasicStroke(3));
        g.drawArc(145, 43 + move, 20, 20, 210, 120);

        // Whiskers
        g.setColor(outline);
        g.setStroke(new BasicStroke(1.5f));

        g.drawLine(120, 99 + move, 91, 92 + move);
        g.drawLine(120, 106 + move, 91, 108 + move);

        g.drawLine(197, 99 + move, 226, 92 + move);
        g.drawLine(197, 106 + move, 226, 108 + move);

        drawFace(g, 160, 91 + move, 3);
    }

    // DOG
    private void drawDog(Graphics2D g, int move) {

        Color fur = new Color(220, 170, 115);

        Graphics2D tail = (Graphics2D) g.create();

        tail.rotate(
                Math.sin(tick * 0.2) * 0.2,
                195, 125 + move);

        tail.setColor(fur);
        tail.setStroke(new BasicStroke(
                13, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        tail.drawLine(190, 125 + move, 235, 100 + move);
        tail.dispose();

        g.setColor(fur);
        g.fillOval(105, 100 + move, 110, 60);
        g.fillOval(95, 48 + move, 40, 70);
        g.fillOval(175, 48 + move, 40, 70);
        g.fillOval(105, 40 + move, 100, 95);

        g.setColor(new Color(250, 225, 195));
        g.fillOval(130, 95 + move, 55, 35);

        drawFace(g, 155, 85 + move, 2);
    }

    // TURTLE
    private void drawTurtle(Graphics2D g, int move) {

        Color green = new Color(130, 180, 125);

        g.setColor(green);
        g.fillOval(95, 125 + move, 40, 30);
        g.fillOval(180, 125 + move, 40, 30);

        g.setColor(new Color(145, 120, 90));
        g.fillOval(105, 85 + move, 110, 70);

        g.setColor(new Color(190, 160, 120));
        g.setStroke(new BasicStroke(3));

        g.drawArc(120, 95 + move, 80, 45, 0, 180);
        g.drawLine(160, 88 + move, 160, 150 + move);

        g.setColor(green);
        g.fillOval(165, 55 + move, 80, 75);

        drawFace(g, 205, 94 + move, 2);
    }

    // Common face for DOG and TURTLE
    private void drawFace(
            Graphics2D g,
            int centerX,
            int centerY,
            int cheekSize) {

        g.setColor(new Color(75, 55, 45));

        boolean blink = tick % 50 < 3;

        if (blink) {

            g.setStroke(new BasicStroke(2));

            g.drawLine(
                    centerX - 18, centerY - 5,
                    centerX - 9, centerY - 5);

            g.drawLine(
                    centerX + 9, centerY - 5,
                    centerX + 18, centerY - 5);

        } else {

            g.fillOval(centerX - 17, centerY - 12, 8, 13);
            g.fillOval(centerX + 9, centerY - 12, 8, 13);
        }

        g.setColor(new Color(110, 80, 75));
        g.fillOval(centerX - 4, centerY + 5, 8, 6);

        g.setColor(new Color(75, 55, 45));
        g.setStroke(new BasicStroke(2));

        if (happyTicks > 0 || "HAPPY".equals(mood)) {

            g.drawArc(
                    centerX - 12, centerY + 8,
                    12, 12, 200, 140);

            g.drawArc(
                    centerX, centerY + 8,
                    12, 12, 200, 140);

        } else if ("SICK".equals(mood)) {

            g.drawArc(
                    centerX - 7, centerY + 15,
                    14, 8, 20, 140);

        } else {

            g.drawLine(
                    centerX, centerY + 12,
                    centerX, centerY + 18);
        }

        g.setColor(new Color(240, 155, 155, 150));

        g.fillOval(
                centerX - 45, centerY + 10,
                17 + cheekSize, 10);

        g.fillOval(
                centerX + 28, centerY + 10,
                17 + cheekSize, 10);
    }
}
