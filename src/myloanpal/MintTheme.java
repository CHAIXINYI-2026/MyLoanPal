package myloanpal;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

public class MintTheme {

    // 与登录页完全一致的韩系薄荷小屋色板
    
    // MyLoanPal - Cute Minimal Mint Theme
    public static final Color MINT_BG = new Color(238, 246, 238);
    public static final Color CREAM_CARD = new Color(255, 255, 255);
    public static final Color INPUT_BG = new Color(255, 255, 255);

    public static final Color EMERALD = new Color(180, 211, 187);   
    public static final Color EMERALD_HOVER = new Color(125, 158, 135);
    public static final Color EMERALD_SOFT = new Color(220, 233, 223);

    public static final Color TEXT_INK = new Color(70, 86, 77);
    public static final Color TEXT_MUTED = new Color(135, 149, 139);
    public static final Color BORDER_WARM = new Color(205, 220, 207);

    public static final Color SKETCH_LINE = new Color(82, 96, 87);
    public static final Color CORAL_RED = new Color(225, 125, 120);
    public static final Color WARM_GOLD = new Color(230, 187, 105);


    // 共享给宠物组件的实时状态（自动从界面读取 Health 同步表情）
    private static int currentPetHealth = 80;
    private static boolean isPetSad = false;

    public static void applyTo(Container root) {
        UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);
        UIManager.put("TabbedPane.tabsOverlapBorder", Boolean.TRUE);
        scanPetState(root);
        styleRecursive(root);
        root.revalidate();
        root.repaint();
    }

    // 预扫描宠物当前健康度与心情状态
    private static void scanPetState(Component comp) {
        if (comp instanceof JProgressBar) {
            JProgressBar pb = (JProgressBar) comp;
            currentPetHealth = pb.getValue();
            isPetSad = currentPetHealth < 45;
        } else if (comp instanceof JLabel) {
            String t = ((JLabel) comp).getText();
            if (t != null && t.toLowerCase().contains("mood:")) {
                isPetSad = t.toLowerCase().contains("sad") || t.toLowerCase().contains("hungry") || t.toLowerCase().contains("low");
            }
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                scanPetState(child);
            }
        }
    }

    private static void styleRecursive(Component comp) {
        
        if (comp instanceof SimulatorPanel) {
            return;
        }
        if (comp instanceof JTabbedPane) {
            styleTabbedPane((JTabbedPane) comp);
        } else if (comp instanceof JPanel) {
            JPanel p = (JPanel) comp;
            Color bg = p.getBackground();
            if (p.getBorder() instanceof TitledBorder) {
                String title = ((TitledBorder) p.getBorder()).getTitle();
                p.setBackground(CREAM_CARD);
                p.setBorder(BorderFactory.createCompoundBorder(
                        new HandDrawnCardBorder(title),
                        BorderFactory.createEmptyBorder(30, 18, 16, 18)
                ));
            } else if (isDefaultGray(bg) || isIceBlue(bg)) {
                if (p.getBorder() != null && !(p.getBorder() instanceof javax.swing.border.EmptyBorder)) {
                    p.setBackground(CREAM_CARD);
                    p.setBorder(BorderFactory.createCompoundBorder(
                            new RoundedSketchBorder(BORDER_WARM, 22, 1.4f, false),
                            BorderFactory.createEmptyBorder(14, 18, 14, 18)
                    ));
                } else {
                    p.setBackground(MINT_BG);
                    // 给最外层主画布加上淡淡的韩系猫爪印水印
                    if (p.getParent() != null && p.getParent().getParent() == null) {
                        p.setBorder(new PawWatermarkBorder());
                    }
                }
            }
        } else if (comp instanceof JButton) {
            styleButton((JButton) comp);
        } else if (comp instanceof JTextField) {
            styleTextField((JTextField) comp);
        } else if (comp instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) comp;
            cb.setBackground(INPUT_BG);
            cb.setForeground(TEXT_INK);
            cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            cb.setBorder(new RoundedSketchBorder(BORDER_WARM, 14, 1.3f, false));
        } else if (comp instanceof JTextArea) {
            styleTextArea((JTextArea) comp);
        } else if (comp instanceof JScrollPane) {
            styleScrollPane((JScrollPane) comp);
        } else if (comp instanceof JProgressBar) {
            styleProgressBar((JProgressBar) comp);
        } else if (comp instanceof JLabel) {
            JLabel lbl = (JLabel) comp;
            String txt = lbl.getText();
            if (txt != null && (txt.contains("=-") || txt.contains("^_^") || txt.contains("o_o") || txt.contains(">_<") || txt.contains("T_T"))) {
                upgradeAsciiPetToCuteCat(lbl);
            } else if (txt != null && txt.startsWith("Logged in as")) {
                // 顶部用户状态升级为带小猫徽章的胶囊标签
                lbl.setForeground(EMERALD);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setOpaque(true);
                lbl.setBackground(CREAM_CARD);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedSketchBorder(BORDER_WARM, 18, 1.3f, false),
                        BorderFactory.createEmptyBorder(5, 14, 5, 14)
                ));
                lbl.setText("  " + txt);
            } else {
                if (isDefaultDarkOrBlue(lbl.getForeground())) {
                    lbl.setForeground(TEXT_INK);
                }
                if (lbl.getFont() != null) {
                    lbl.setFont(new Font("Segoe UI", lbl.getFont().getStyle(), lbl.getFont().getSize()));
                }
            }
        }

        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                styleRecursive(child);
            }
        }
    }

    private static boolean isDefaultGray(Color c) {
        if (c == null) return true;
        return Math.abs(c.getRed() - c.getGreen()) < 10 && Math.abs(c.getGreen() - c.getBlue()) < 10 && c.getRed() > 210 && c.getRed() < 248;
    }

    private static boolean isIceBlue(Color c) {
        if (c == null) return false;
        return c.getBlue() > c.getRed() + 15 && c.getRed() > 210;
    }

    private static boolean isDefaultDarkOrBlue(Color c) {
        if (c == null) return true;
        return (c.getRed() < 60 && c.getGreen() < 60 && c.getBlue() < 60) || (c.getBlue() > 140 && c.getRed() < 60);
    }

    // ==================== 1. 带聚焦光圈的圆角输入框 ====================
    private static void styleTextField(JTextField tf) {
        tf.setBackground(INPUT_BG);
        tf.setForeground(TEXT_INK);
        tf.setCaretColor(EMERALD);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        RoundedSketchBorder normalBorder = new RoundedSketchBorder(BORDER_WARM, 14, 1.3f, false);
        RoundedSketchBorder focusBorder = new RoundedSketchBorder(EMERALD, 14, 2.0f, true);

        tf.setBorder(BorderFactory.createCompoundBorder(normalBorder, BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(focusBorder, BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            }
            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(normalBorder, BorderFactory.createEmptyBorder(6, 12, 6, 12)));
            }
        });
    }

    // ==================== 2. 文本区自动渲染手账流水卡片（兼容原始数据格式） ====================
    private static void styleTextArea(JTextArea ta) {
        ta.setBackground(CREAM_CARD);
        ta.setForeground(TEXT_INK);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ta.setMargin(new Insets(12, 14, 12, 14));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
    }

    // ==================== 3. 纤细薄荷绿圆角滚动条 ====================
    private static void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(CREAM_CARD);
        sp.setBorder(new RoundedSketchBorder(BORDER_WARM, 18, 1.4f, false));
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
    }

    private static void styleScrollBar(JScrollBar sb) {
        if (sb == null) return;
        sb.setPreferredSize(new Dimension(10, 10));
        sb.setOpaque(false);
        sb.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(175, 208, 195);
                this.trackColor = CREAM_CARD;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroBtn(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroBtn(); }
            private JButton zeroBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging ? EMERALD : thumbColor);
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
                g2.dispose();
            }
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(CREAM_CARD);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }
        });
    }

    // ==================== 4. 胶囊圆角 Tab 导航栏 ====================
    private static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setBackground(MINT_BG);
        tabs.setForeground(TEXT_INK);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(6, 12, 8, 12);
                tabInsets = new Insets(10, 20, 10, 20);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(8, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int pad = 3;
                if (isSelected) {
                    g2.setColor(EMERALD);
                    g2.fillRoundRect(x + pad, y + 2, w - pad * 2, h - 4, 22, 22);
                } else {
                    g2.setColor(CREAM_CARD);
                    g2.fillRoundRect(x + pad, y + 2, w - pad * 2, h - 4, 22, 22);
                    g2.setColor(BORDER_WARM);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawRoundRect(x + pad, y + 2, w - pad * 2, h - 4, 22, 22);
                }
                g2.dispose();
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(font);
                g2.setColor(isSelected ? new Color(55, 82, 65) : TEXT_INK);
                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
                g2.dispose();
            }

            @Override protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {}
            @Override protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}
            @Override protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {}
        });
    }

    // ==================== 5. 祖母绿 / 奶油白胶囊按钮 ====================
    private static void styleButton(JButton btn) {
        String text = btn.getText() == null ? "" : btn.getText().toLowerCase();
        boolean isPrimary = text.contains("add") || text.contains("save") || text.contains("deposit")
                || text.contains("advice") || text.contains("fill") || text.contains("talk") || text.contains("play")
                || text.contains("calculate") || text.contains("simulate");
        boolean isDanger = text.contains("withdraw") || text.contains("delete") || text.contains("reset");

        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);

        if (btn.getPreferredSize().height < 36) {
            btn.setPreferredSize(new Dimension(Math.max(btn.getPreferredSize().width + 24, 110), 38));
        }

        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = b.getWidth();
                int h = b.getHeight();
                boolean pressed = b.getModel().isPressed();
                boolean hover = b.getModel().isRollover();
                int yOff = pressed ? 1 : 0;

                if (isPrimary) {
                    g2.setColor(pressed ? new Color(105, 135, 115) : (hover ? EMERALD_HOVER : EMERALD));
                    g2.fillRoundRect(1, yOff + 1, w - 2, h - 3, 30, 30);
                    g2.setColor(new Color(55, 82, 65));
                } else if (isDanger) {
                    g2.setColor(hover ? new Color(255, 240, 238) : CREAM_CARD);
                    g2.fillRoundRect(1, yOff + 1, w - 2, h - 3, 30, 30);
                    g2.setColor(CORAL_RED);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, yOff + 1, w - 2, h - 3, 30, 30);
                } else {
                    g2.setColor(hover ? EMERALD_SOFT : CREAM_CARD);
                    g2.fillRoundRect(1, yOff + 1, w - 2, h - 3, 30, 30);
                    g2.setColor(BORDER_WARM);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, yOff + 1, w - 2, h - 3, 30, 30);
                    g2.setColor(TEXT_INK);
                }

                FontMetrics fm = g2.getFontMetrics();
                String t = b.getText();
                int tx = (w - fm.stringWidth(t)) / 2;
                int ty = yOff + (h - 2 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(t, tx, ty);
                g2.dispose();
            }
        });
    }

    // ==================== 6. 糖果圆角健康进度条（自动同步猫猫心情） ====================
    private static void styleProgressBar(JProgressBar bar) {
        
        // Keep Monthly Budget Mission's custom progress bar
        if (bar.getString() != null
                && bar.getString().contains("%")) {
            return;
        }
        bar.setPreferredSize(new Dimension(bar.getPreferredSize().width, 28));
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        bar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bar.addChangeListener(e -> {
            currentPetHealth = bar.getValue();
            isPetSad = currentPetHealth < 45;
        });
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                double pct = bar.getPercentComplete();

                g2.setColor(CREAM_CARD);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
                g2.setColor(BORDER_WARM);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);

                int fillW = Math.max(h, (int) ((w - 4) * pct));
                if (pct > 0) {
                    g2.setColor(pct > 0.45 ? EMERALD : (pct > 0.25 ? WARM_GOLD : CORAL_RED));
                    g2.fillRoundRect(2, 2, Math.min(w - 4, fillW), h - 4, h - 4, h - 4);
                }

                if (bar.isStringPainted()) {
                    g2.setFont(bar.getFont());
                    String s = bar.getString();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.setColor(pct > 0.52 ? Color.WHITE : TEXT_INK);
                    g2.drawString(s, (w - fm.stringWidth(s)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
                }
                g2.dispose();
            }
        });
    }

    // ==================== 7. 会呼吸、会变脸、可互动的韩系白猫 Mochi ====================
    private static void upgradeAsciiPetToCuteCat(JLabel targetLabel) {
        targetLabel.setText("");
        targetLabel.setPreferredSize(new Dimension(260, 155));
        targetLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        targetLabel.setToolTipText("Click Mochi to pet!");

        JPanel catCanvas = new JPanel() {
            float t = 0f;
            // 纯数组 + 计数器替代 ArrayList，完全符合无 Collections 规则
            static final int MAX_HEARTS = 40;
            final double[][] hearts = new double[MAX_HEARTS][3];
            int heartCount = 0;

            {
                setOpaque(false);
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        for (int i = 0; i < 5; i++) {
                            if (heartCount < MAX_HEARTS) {
                                hearts[heartCount][0] = e.getX() + (Math.random() - 0.5) * 40;
                                hearts[heartCount][1] = e.getY() - 10;
                                hearts[heartCount][2] = 1.0;
                                heartCount++;
                            }
                        }
                    }
                });
                new Timer(30, e -> {
                    t += 0.08f;
                    int i = 0;
                    while (i < heartCount) {
                        hearts[i][1] -= 1.5;
                        hearts[i][2] -= 0.025;
                        if (hearts[i][2] <= 0) {
                            hearts[i][0] = hearts[heartCount - 1][0];
                            hearts[i][1] = hearts[heartCount - 1][1];
                            hearts[i][2] = hearts[heartCount - 1][2];
                            heartCount--;
                        } else {
                            i++;
                        }
                    }
                    if (isShowing()) repaint();
                }).start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2;
                int bob = (int) (Math.sin(t) * 3);
                int cy = getHeight() / 2 + 8 + bob;

                // 柔和薄荷底圈
                g2.setColor(EMERALD_SOFT);
                g2.fill(new Ellipse2D.Double(cx - 62, cy - 54, 124, 114));

                // 白色圆脸与猫耳
                g2.setColor(Color.WHITE);
                Path2D head = new Path2D.Double();
                head.moveTo(cx - 44, cy - 10);
                head.lineTo(cx - 40, cy - 48);
                head.lineTo(cx - 15, cy - 29);
                head.quadTo(cx, cy - 33, cx + 15, cy - 29);
                head.lineTo(cx + 40, cy - 48);
                head.lineTo(cx + 44, cy - 10);
                head.quadTo(cx + 50, cy + 33, cx, cy + 35);
                head.quadTo(cx - 50, cy + 33, cx - 44, cy - 10);
                head.closePath();
                g2.fill(head);

                g2.setColor(SKETCH_LINE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(head);

                // 腮红
                g2.setColor(isPetSad ? new Color(165, 200, 235, 160) : new Color(248, 175, 170, 175));
                g2.fill(new Ellipse2D.Double(cx - 35, cy + 6, 14, 8));
                g2.fill(new Ellipse2D.Double(cx + 21, cy + 6, 14, 8));

                // 韩系细线圆眼镜
                g2.setColor(SKETCH_LINE);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new Ellipse2D.Double(cx - 27, cy - 12, 22, 22));
                g2.draw(new Ellipse2D.Double(cx + 5, cy - 12, 22, 22));
                g2.drawLine(cx - 5, cy - 2, cx + 5, cy - 2);

                if (isPetSad) {
                    // 健康度低时的委屈表情 (> <) + 额头小汗滴
                    g2.drawLine(cx - 21, cy - 5, cx - 12, cy - 1);
                    g2.drawLine(cx - 21, cy + 3, cx - 12, cy - 1);
                    g2.drawLine(cx + 21, cy - 5, cx + 12, cy - 1);
                    g2.drawLine(cx + 21, cy + 3, cx + 12, cy - 1);
                    g2.draw(new Arc2D.Double(cx - 6, cy + 8, 12, 7, 0, 180, Arc2D.OPEN));

                    g2.setColor(new Color(120, 195, 240));
                    g2.fill(new Ellipse2D.Double(cx + 30, cy - 24, 6, 10));
                } else {
                    // 健康开心时的弯弯笑眼 + 小猫嘴 ω
                    g2.draw(new Arc2D.Double(cx - 22, cy - 5, 12, 8, 0, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(cx + 10, cy - 5, 12, 8, 0, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(cx - 6, cy + 6, 6, 5, 180, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(cx, cy + 6, 6, 5, 180, 180, Arc2D.OPEN));
                }

                // 胡须
                g2.setColor(SKETCH_LINE);
                g2.drawLine(cx - 50, cy, cx - 37, cy + 2);
                g2.drawLine(cx - 48, cy + 8, cx - 36, cy + 7);
                g2.drawLine(cx + 37, cy + 2, cx + 50, cy);
                g2.drawLine(cx + 36, cy + 7, cx + 48, cy + 8);

                // 点击冒出的小爱心
                for (int i = 0; i < heartCount; i++) {
                    double[] h = hearts[i];
                    int alpha = (int) (h[2] * 255);
                    g2.setColor(new Color(236, 102, 102, Math.max(0, alpha)));
                    int hx = (int) h[0], hy = (int) h[1];
                    g2.fill(new Ellipse2D.Double(hx - 5, hy - 3, 6, 6));
                    g2.fill(new Ellipse2D.Double(hx, hy - 3, 6, 6));
                    Path2D p = new Path2D.Double();
                    p.moveTo(hx - 5, hy + 1);
                    p.lineTo(hx + 0.5, hy + 7);
                    p.lineTo(hx + 6, hy + 1);
                    g2.fill(p);
                }
                g2.dispose();
            }
        };

        targetLabel.setLayout(new java.awt.BorderLayout());
        targetLabel.add(catCanvas, java.awt.BorderLayout.CENTER);
    }

    // ==================== 自定义圆角、手账卡片与猫爪水印边框 ====================
    private static class RoundedSketchBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final float stroke;
        private final boolean glow;

        RoundedSketchBorder(Color color, int radius, float stroke, boolean glow) {
            this.color = color;
            this.radius = radius;
            this.stroke = stroke;
            this.glow = glow;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (glow) {
                g2.setColor(new Color(0, 133, 104, 38));
                g2.setStroke(new BasicStroke(3.5f));
                g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, radius, radius);
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(stroke));
            g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, radius, radius);
            g2.dispose();
        }
    }

    private static class HandDrawnCardBorder extends AbstractBorder {
        private final String title;

        HandDrawnCardBorder(String title) {
            this.title = title;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(BORDER_WARM);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, 24, 24);

            if (title != null && !title.isEmpty()) {
                g2.setColor(new Color(55, 82, 65));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.drawString(title, x + 20, y + 23);

                // 标题右侧淡淡的手账小波浪装饰线
                int tw = g2.getFontMetrics().stringWidth(title);
                g2.setColor(new Color(0, 133, 104, 75));
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 28 + tw, y + 19, x + 52 + tw, y + 19);
            }
            g2.dispose();
        }
    }

    private static class PawWatermarkBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(186, 212, 200, 110));
            drawMiniPaw(g2, width - 48, height - 42);
            drawMiniPaw(g2, 36, height - 36);
            g2.dispose();
        }

        private void drawMiniPaw(Graphics2D g2, int cx, int cy) {
            g2.fill(new Ellipse2D.Double(cx - 8, cy - 3, 16, 12));
            g2.fill(new Ellipse2D.Double(cx - 10, cy - 10, 5, 6));
            g2.fill(new Ellipse2D.Double(cx - 3, cy - 13, 5, 6));
            g2.fill(new Ellipse2D.Double(cx + 4, cy - 10, 5, 6));
        }
    }
}