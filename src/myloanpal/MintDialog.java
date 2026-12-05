package myloanpal;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Pop-up windows with one soft mint look for the whole application: a rounded white card
 * with a shadow, a coloured round icon, a title, a short message and pill-shaped buttons.
 * The pop-up fades in, can be dragged, and closes with the Escape key.
 */
public class MintDialog {
    // message types (same values as JOptionPane)
    public static final int ERROR_MESSAGE = 0;
    public static final int INFORMATION_MESSAGE = 1;
    public static final int WARNING_MESSAGE = 2;
    public static final int QUESTION_MESSAGE = 3;
    public static final int PLAIN_MESSAGE = -1;

    // option types and results (same values as JOptionPane)
    public static final int DEFAULT_OPTION = -1;
    public static final int YES_NO_OPTION = 0;
    public static final int YES_NO_CANCEL_OPTION = 1;
    public static final int OK_CANCEL_OPTION = 2;
    public static final int YES_OPTION = 0;
    public static final int NO_OPTION = 1;
    public static final int CANCEL_OPTION = 2;
    public static final int OK_OPTION = 0;
    public static final int CLOSED_OPTION = -1;

    // palette
    private static final Color GREEN = new Color(94, 143, 108);
    private static final Color GREEN_LIGHT = new Color(221, 238, 225);
    private static final Color AMBER = new Color(217, 154, 43);
    private static final Color AMBER_LIGHT = new Color(252, 239, 213);
    private static final Color CORAL = new Color(209, 111, 106);
    private static final Color CORAL_LIGHT = new Color(251, 227, 225);
    private static final Color CORAL_BUTTON = new Color(196, 91, 86);
    private static final Color CARD = new Color(252, 255, 252);
    private static final Color CARD_BORDER = new Color(215, 230, 217);
    private static final Color TEXT_DARK = new Color(55, 82, 65);
    private static final Color TEXT_MUTED = new Color(95, 115, 102);
    private static final Color BUTTON_BORDER = new Color(190, 208, 194);

    private static final int SHADOW = 16;
    private static final int ARC = 28;

    // ---------- standard message & confirm calls ----------
    public static void showMessageDialog(Component parent, Object message) {
        showMessageDialog(parent, message, "Message", INFORMATION_MESSAGE);
    }

    public static void showMessageDialog(Component parent, Object message, String title, int messageType) {
        show(parent, message, title, messageType,
                new String[]{"OK"}, new int[]{OK_OPTION});
    }

    public static int showConfirmDialog(Component parent, Object message) {
        return showConfirmDialog(parent, message, "Select an Option", YES_NO_CANCEL_OPTION, QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component parent, Object message, String title, int optionType) {
        return showConfirmDialog(parent, message, title, optionType, QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component parent, Object message, String title,
                                        int optionType, int messageType) {
        if (optionType == YES_NO_OPTION) {
            return show(parent, message, title, messageType,
                    new String[]{"No", "Yes"}, new int[]{NO_OPTION, YES_OPTION});
        } else if (optionType == YES_NO_CANCEL_OPTION) {
            return show(parent, message, title, messageType,
                    new String[]{"Cancel", "No", "Yes"}, new int[]{CANCEL_OPTION, NO_OPTION, YES_OPTION});
        } else if (optionType == OK_CANCEL_OPTION) {
            return show(parent, message, title, messageType,
                    new String[]{"Cancel", "OK"}, new int[]{CANCEL_OPTION, OK_OPTION});
        }
        return show(parent, message, title, messageType, new String[]{"OK"}, new int[]{OK_OPTION});
    }

    // ---------- custom component / form calls ----------
    public static void showCustomMessageDialog(Component parent, JComponent content, String title) {
        showComponent(parent, content, title, INFORMATION_MESSAGE,
                new String[]{"OK"}, new int[]{OK_OPTION});
    }

    public static int showCustomConfirmDialog(Component parent, JComponent content, String title, int optionType) {
        if (optionType == YES_NO_OPTION) {
            return showComponent(parent, content, title, QUESTION_MESSAGE,
                    new String[]{"No", "Yes"}, new int[]{NO_OPTION, YES_OPTION});
        } else if (optionType == OK_CANCEL_OPTION) {
            return showComponent(parent, content, title, QUESTION_MESSAGE,
                    new String[]{"Cancel", "OK"}, new int[]{CANCEL_OPTION, OK_OPTION});
        }
        return showComponent(parent, content, title, QUESTION_MESSAGE,
                new String[]{"OK"}, new int[]{OK_OPTION});
    }

    // ---------- building text pop-up ----------
    private static int show(Component parent, Object message, String titleText, int messageType,
                            String[] labels, int[] results) {
        String title = (titleText == null || titleText.trim().isEmpty()) ? "Message" : titleText.trim();
        String lower = title.toLowerCase();
        boolean danger = lower.contains("delete") || lower.contains("remove") || lower.contains("reset");

        Color accent = GREEN;
        Color light = GREEN_LIGHT;
        Color mainButton = GREEN;
        String symbol = "i";
        if (danger) {
            accent = CORAL;
            light = CORAL_LIGHT;
            mainButton = CORAL_BUTTON;
            symbol = "!";
        } else if (messageType == WARNING_MESSAGE) {
            accent = AMBER;
            light = AMBER_LIGHT;
            mainButton = AMBER;
            symbol = "!";
        } else if (messageType == ERROR_MESSAGE) {
            accent = CORAL;
            light = CORAL_LIGHT;
            mainButton = CORAL_BUTTON;
            symbol = "x";
        } else if (messageType == QUESTION_MESSAGE) {
            symbol = "?";
        } else if (messageType == PLAIN_MESSAGE) {
            symbol = "";
        }

        Window owner = null;
        if (parent instanceof Window) {
            owner = (Window) parent;
        } else if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException e) {
            // Fallback for older platforms
        }
        int[] result = {CLOSED_OPTION};

        JPanel root = createCardRootPanel(SHADOW + 26, SHADOW + 34, SHADOW + 30, SHADOW + 34);

        if (!symbol.isEmpty()) {
            IconBadge icon = new IconBadge(symbol, accent, light);
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            root.add(icon);
            root.add(Box.createVerticalStrut(12));
        }

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(titleLabel);
        root.add(Box.createVerticalStrut(8));

        JLabel messageLabel = new JLabel("<html><div style='text-align:center;width:300px'>"
                + toHtml(clean(message)) + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(TEXT_MUTED);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(messageLabel);
        root.add(Box.createVerticalStrut(22));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        PillButton mainBtn = null;
        for (int i = 0; i < labels.length; i++) {
            boolean isMain = (i == labels.length - 1);
            PillButton b = new PillButton(labels[i], isMain, mainButton);
            final int value = results[i];
            b.addActionListener(e -> {
                result[0] = value;
                dialog.dispose();
            });
            buttons.add(b);
            if (isMain) {
                mainBtn = b;
            }
        }
        root.add(buttons);

        attachWindowInteractions(dialog, root, owner, mainBtn);
        dialog.setVisible(true);
        return result[0];
    }

    // ---------- building custom component pop-up ----------
    private static int showComponent(Component parent, JComponent customContent, String titleText,
                                     int messageType, String[] labels, int[] results) {
        String title = (titleText == null || titleText.trim().isEmpty()) ? "Message" : titleText.trim();
        Window owner = (parent instanceof Window) ? (Window) parent
                : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);

        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException e) {
            // Fallback for older platforms
        }
        int[] result = {CLOSED_OPTION};

        JPanel root = createCardRootPanel(SHADOW + 22, SHADOW + 28, SHADOW + 26, SHADOW + 28);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(titleLabel);
        root.add(Box.createVerticalStrut(14));

        customContent.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(customContent);
        root.add(Box.createVerticalStrut(20));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        PillButton mainBtn = null;
        for (int i = 0; i < labels.length; i++) {
            boolean isMain = (i == labels.length - 1);
            PillButton b = new PillButton(labels[i], isMain, GREEN);
            final int value = results[i];
            b.addActionListener(e -> {
                result[0] = value;
                dialog.dispose();
            });
            buttons.add(b);
            if (isMain) {
                mainBtn = b;
            }
        }
        root.add(buttons);

        attachWindowInteractions(dialog, root, owner, mainBtn);
        dialog.setVisible(true);
        return result[0];
    }

    private static JPanel createCardRootPanel(int top, int left, int bottom, int right) {
        JPanel root = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                for (int i = SHADOW; i >= 1; i--) {
                    int inset = SHADOW - i;
                    int alpha = Math.max(1, (int) (1 + inset * 0.35));
                    g2.setColor(new Color(40, 70, 50, alpha));
                    g2.fillRoundRect(inset, inset + 4, w - 2 * inset, h - 2 * inset - 4, ARC + 4, ARC + 4);
                }
                g2.setColor(CARD);
                g2.fillRoundRect(SHADOW, SHADOW, w - 2 * SHADOW, h - 2 * SHADOW - 4, ARC, ARC);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(SHADOW, SHADOW, w - 2 * SHADOW - 1, h - 2 * SHADOW - 5, ARC, ARC);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        return root;
    }

    private static void attachWindowInteractions(JDialog dialog, JPanel root, Window owner, PillButton mainBtn) {
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        root.getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        Point[] start = {null};
        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                start[0] = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (start[0] != null) {
                    Point p = dialog.getLocation();
                    dialog.setLocation(p.x + e.getX() - start[0].x, p.y + e.getY() - start[0].y);
                }
            }
        };
        root.addMouseListener(drag);
        root.addMouseMotionListener(drag);

        dialog.setContentPane(root);
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().setDefaultButton(mainBtn);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        try {
            dialog.setOpacity(0f);
            float[] alpha = {0f};
            Timer fade = new Timer(15, null);
            fade.addActionListener(e -> {
                alpha[0] += 0.14f;
                if (alpha[0] >= 1f) {
                    alpha[0] = 1f;
                    fade.stop();
                }
                dialog.setOpacity(alpha[0]);
            });
            fade.start();
        } catch (UnsupportedOperationException e) {
            // No fade on unsupported platforms
        }
    }

    // ---------- helpers ----------
    private static String clean(Object message) {
        String s = String.valueOf(message);
        s = s.replaceAll("(?i)<br\\s*/?>", "\n").replaceAll("(?i)</(div|p)>", "\n").replaceAll("<[^>]*>", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isSurrogate(c) || c == '\ufe0f') {
                continue;
            }
            sb.append(c);
        }
        return sb.toString().replaceAll("\n{3,}", "\n\n").trim();
    }

    private static String toHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private static class IconBadge extends JComponent {
        private final String symbol;
        private final Color accent;
        private final Color light;

        IconBadge(String symbol, Color accent, Color light) {
            this.symbol = symbol;
            this.accent = accent;
            this.light = light;
            setPreferredSize(new Dimension(76, 76));
            setMaximumSize(new Dimension(76, 76));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(light);
            g2.fillOval(0, 0, w, h);
            g2.setColor(accent);
            g2.fillOval(9, 9, w - 18, h - 18);
            g2.setColor(Color.WHITE);
            if (symbol.equals("x")) {
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(w / 2 - 10, h / 2 - 10, w / 2 + 10, h / 2 + 10);
                g2.drawLine(w / 2 + 10, h / 2 - 10, w / 2 - 10, h / 2 + 10);
            } else {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
                FontMetrics fm = g2.getFontMetrics();
                int x = (w - fm.stringWidth(symbol)) / 2;
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(symbol, x, y);
            }
            g2.dispose();
        }
    }

    private static class PillButton extends JButton {
        private final boolean main;
        private final Color fill;
        private boolean hover = false;

        PillButton(String text, boolean main, Color fill) {
            super(text);
            this.main = main;
            this.fill = fill;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(main ? Color.WHITE : TEXT_DARK);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 30, 11, 30));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (main) {
                Color c = getModel().isPressed() ? fill.darker().darker() : (hover ? fill.darker() : fill);
                g2.setColor(c);
                g2.fillRoundRect(0, 0, w, h, h, h);
            } else {
                g2.setColor(hover ? new Color(238, 246, 238) : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, h, h);
                g2.setColor(BUTTON_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}