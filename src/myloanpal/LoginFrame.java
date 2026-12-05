package myloanpal;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private final UserManager userManager;
    private final PetManager petManager;

    // 匹配新图卡片内的柔和奶油底色与文字色
    private final Color cardCreamBg = new Color(251, 249, 243);
    private final Color inputTextColor = new Color(56, 78, 72);
    private final Color hintGrey = new Color(172, 178, 174);
    private final Color brandTeal = new Color(46, 128, 108);
    private final Color sketchLine = new Color(68, 58, 50);

    private final HintTextField idField = new HintTextField("e.g. U001");
    private final HintPasswordField passwordField = new HintPasswordField("e.g. 1234");
    private final JButton togglePwdBtn = new JButton();
    private final JButton loginButton = new JButton();
    private final JButton demoFillBtn = new JButton();
    private final JButton createAccountBtn = new JButton();

    private static final double CREATE_LINK_Y = 0.748;

    // 交互与轻量动态状态
    private boolean isTypingPassword = false;
    private boolean isPasswordVisible = false;
    private boolean isLoginHovered = false;
    private boolean isLoginPressed = false;
    private boolean isCreateHovered = false;
    private float animTime = 0f;
    private int noteTick = 0;

    private String errorMessage = "";

    // 纯数组 + 计数器替代 ArrayList，完全符合无 Collections 规则
    private static final int MAX_PARTICLES = 80;
    private final SketchParticle[] particles = new SketchParticle[MAX_PARTICLES];
    private int particleCount = 0;

    private final DesignPanel panel = new DesignPanel();

    public LoginFrame(UserManager userManager, PetManager petManager) {
        super("MyLoanPal - Log in");

        this.userManager = userManager;
        this.petManager = petManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(900, 620));
        setSize(1120, 770);
        setLocationRelativeTo(null);

        panel.setLayout(null);

        styleField(idField);
        styleField(passwordField);
        passwordField.setEchoChar('•');

        setupGhostButton(togglePwdBtn, "Show / Hide Password");
        setupGhostButton(loginButton, "Log in");
        setupGhostButton(demoFillBtn, "Click to auto-fill U001 / 1234");
        setupGhostButton(createAccountBtn, "Create a new student account");

        setupInteractions();

        panel.add(idField);
        panel.add(passwordField);
        panel.add(togglePwdBtn);
        panel.add(loginButton);
        panel.add(demoFillBtn);
        panel.add(createAccountBtn);

        setContentPane(panel);
        getRootPane().setDefaultButton(loginButton);

        // 40FPS 轻量动态粒子循环（漂浮音符 & 点击爱心/金币）
        Timer timer = new Timer(25, e -> updateAnimation());
        timer.start();
    }

    private void addParticle(SketchParticle sp) {
        if (particleCount < MAX_PARTICLES) {
            particles[particleCount++] = sp;
        }
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        field.setForeground(inputTextColor);
        field.setCaretColor(brandTeal);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
    }

    private void setupGhostButton(JButton btn, String tip) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tip);
    }

    private void setupInteractions() {
        idField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isTypingPassword = false;
                errorMessage = "";
            }
        });

        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isTypingPassword = true;
                errorMessage = "";
            }
            @Override
            public void focusLost(FocusEvent e) {
                isTypingPassword = false;
            }
        });

        togglePwdBtn.addActionListener(e -> {
            isPasswordVisible = !isPasswordVisible;
            passwordField.setEchoChar(isPasswordVisible ? (char) 0 : '•');
            passwordField.requestFocus();
            panel.repaint();
        });

        demoFillBtn.addActionListener(e -> {
            idField.setText("U001");
            passwordField.setText("1234");
            isTypingPassword = false;
            errorMessage = "";
            panel.repaint();
        });

        createAccountBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { isCreateHovered = true; panel.repaint(); }
            @Override public void mouseExited(MouseEvent e) { isCreateHovered = false; panel.repaint(); }
        });
        createAccountBtn.addActionListener(e -> showRegisterDialog());

        loginButton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { isLoginHovered = true; panel.repaint(); }
            @Override public void mouseExited(MouseEvent e) { isLoginHovered = false; isLoginPressed = false; panel.repaint(); }
            @Override public void mousePressed(MouseEvent e) { isLoginPressed = true; panel.repaint(); }
            @Override public void mouseReleased(MouseEvent e) { isLoginPressed = false; panel.repaint(); }
        });
        loginButton.addActionListener((ActionEvent e) -> login());

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                double rx = panel.toRelX(p.x);
                double ry = panel.toRelY(p.y);

                if (rx >= 0.02 && rx <= 0.56 && ry >= 0.10 && ry <= 0.95) {
                    if (rx < 0.22 && ry > 0.42 && ry < 0.72) {
                        spawnParticles(p.x, p.y, 2, new Color(242, 185, 58), 4);
                    } else if (rx > 0.20 && rx < 0.40 && ry > 0.75) {
                        spawnParticles(p.x, p.y, 0, sketchLine, 3);
                    } else {
                        spawnParticles(p.x, p.y, 1, new Color(236, 102, 102), 4);
                    }
                }
            }
        });
    }

    private void spawnParticles(int x, int y, int type, Color color, int count) {
        for (int i = 0; i < count; i++) {
            addParticle(new SketchParticle(
                    x + (Math.random() - 0.5) * 36,
                    y - 10,
                    (Math.random() - 0.5) * 1.4,
                    -1.4 - Math.random() * 1.1,
                    type, color));
        }
    }

    private void updateAnimation() {
        animTime += 0.05f;

        noteTick++;
        if (noteTick >= 60 && panel.imgW > 0) {
            noteTick = 0;
            int nx = panel.offsetX + (int) (panel.imgW * 0.29);
            int ny = panel.offsetY + (int) (panel.imgH * 0.58);
            addParticle(new SketchParticle(nx, ny, (Math.random() - 0.4) * 0.8, -1.0, 0, sketchLine));
        }

        int i = 0;
        while (i < particleCount) {
            SketchParticle sp = particles[i];
            sp.x += sp.vx + Math.sin(animTime * 2 + sp.y * 0.05) * 0.3;
            sp.y += sp.vy;
            sp.life -= 0.016f;
            if (sp.life <= 0) {
                particles[i] = particles[particleCount - 1];
                particles[particleCount - 1] = null;
                particleCount--;
            } else {
                i++;
            }
        }

        panel.repaint();
    }

    private void login() {
        try {
            User user = authenticate(
                    idField.getText().trim(),
                    new String(passwordField.getPassword()));

            MainFrame mainFrame = new MainFrame(user, petManager);
            mainFrame.setVisible(true);
            dispose();

        } catch (InvalidInputException e) {
            errorMessage = e.getMessage();
            passwordField.setText("");
            passwordField.requestFocus();
            panel.repaint();

        } catch (RuntimeException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "MainFrame could not open.\n" + e.toString(),
                    "Login Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private User authenticate(String userId, String password)
            throws InvalidInputException {
        if (userId.isEmpty() || password.isEmpty()) {
            throw new InvalidInputException("Please enter your User ID and password.");
        }
        User user = userManager.login(userId, password);
        if (user == null) {
            throw new InvalidInputException("Wrong User ID or password.");
        }
        return user;
    }

    // ==================== NEW: create an account ====================
    private void showRegisterDialog() {
        Color grid = new Color(215, 230, 217);
        Color muted = new Color(125, 140, 130);

        JDialog dialog = new JDialog(this, "Create account", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        User[] created = {null};

        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        styleDialogField(nameField);
        styleDialogField(passField);
        styleDialogField(confirmField);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(cardCreamBg);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(grid, 2), new EmptyBorder(24, 28, 22, 28)));

        JPanel head = new JPanel(new GridLayout(2, 1, 0, 3));
        head.setOpaque(false);
        head.add(dialogLabel("Create account", 21, true, inputTextColor));
        head.add(dialogLabel("Choose a pet to look after your money habits.", 13, false, muted));
        root.add(head, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 12));
        form.setOpaque(false);
        form.add(dialogLabel("Your name", 14, true, inputTextColor));
        form.add(nameField);
        form.add(dialogLabel("Password", 14, true, inputTextColor));
        form.add(passField);
        form.add(dialogLabel("Confirm password", 14, true, inputTextColor));
        form.add(confirmField);
        root.add(form, BorderLayout.CENTER);

        FormButton cancel = new FormButton("Cancel", false, brandTeal);
        FormButton ok = new FormButton("Create account", true, brandTeal);
        cancel.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> {
            try {
                User user = userManager.register(nameField.getText(),
                        new String(passField.getPassword()), new String(confirmField.getPassword()));

                try {
                    new PetCoordinator(petManager).adopt(user.getUserId(), "CAT", "Mochi");
                } catch (InvalidInputException petProblem) {
                    System.out.println("The pet could not be adopted now: " + petProblem.getMessage());
                }
                created[0] = user;
                dialog.dispose();
            } catch (InvalidInputException ex) {
                MintDialog.showMessageDialog(dialog, ex.getMessage(), "Cannot create account",
                        MintDialog.WARNING_MESSAGE);
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(ok);
        root.add(buttons, BorderLayout.SOUTH);

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        root.getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        dialog.setSize(Math.max(dialog.getWidth(), 480), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (created[0] != null) {
            idField.setText(created[0].getUserId());
            passwordField.setText("");
            errorMessage = "";
            passwordField.requestFocusInWindow();
            panel.repaint();
            MintDialog.showMessageDialog(this,
                    "Your account is ready.\nYour user ID is " + created[0].getUserId()
                            + ". Please log in with it.",
                    "Account created", MintDialog.INFORMATION_MESSAGE);
        }
    }

    private JLabel dialogLabel(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private void styleDialogField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(inputTextColor);
        field.setBackground(Color.WHITE);
        field.setCaretColor(brandTeal);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 230, 217), 1), new EmptyBorder(10, 14, 10, 14)));
        field.setPreferredSize(new Dimension(200, 44));
    }

    private static class FormButton extends JButton {
        private final boolean main;
        private final Color color;
        private boolean hover = false;

        FormButton(String text, boolean main, Color color) {
            super(text);
            this.main = main;
            this.color = color;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(main ? Color.WHITE : new Color(56, 78, 72));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (main) {
                g2.setColor(getModel().isPressed() ? color.darker().darker() : (hover ? color.darker() : color));
                g2.fillRoundRect(0, 0, w, h, h, h);
            } else {
                g2.setColor(hover ? new Color(244, 248, 244) : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, h, h);
                g2.setColor(new Color(190, 208, 194));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== 核心画布 ====================
    private class DesignPanel extends JPanel {
        private BufferedImage designImage;
        int offsetX = 0;
        int offsetY = 0;
        int imgW = 0;
        int imgH = 0;

        DesignPanel() {
            loadDesignImage();
        }

        private void loadDesignImage() {
            String[] names = {
                "login_design.png",
                "薄荷小屋里的 MyLoanPal 登录界面.png",
                "login_room.png",
                "login_design.jpg"
            };

            for (String name : names) {
                try {
                    URL resource = LoginFrame.class.getResource("/myloanpal/" + name);
                    if (resource != null) {
                        designImage = ImageIO.read(resource);
                        if (designImage != null) {
                            System.out.println("Loaded from classpath: " + name);
                            return;
                        }
                    }
                } catch (IOException ignored) {}
            }

            File srcDir = new File("src");
            if (srcDir.exists()) {
                File found = findFileRecursive(srcDir, names);
                if (found != null) {
                    try {
                        designImage = ImageIO.read(found);
                        System.out.println("Loaded from folder: " + found.getPath());
                        return;
                    } catch (IOException ignored) {}
                }
            }

            System.err.println("ERROR: Image not found in src/ or any subfolder!");
        }

        private File findFileRecursive(File dir, String[] targetNames) {
            File[] files = dir.listFiles();
            if (files == null) return null;
            for (File f : files) {
                if (f.isDirectory()) {
                    File res = findFileRecursive(f, targetNames);
                    if (res != null) return res;
                } else {
                    for (String target : targetNames) {
                        if (f.getName().equalsIgnoreCase(target)) {
                            return f;
                        }
                    }
                }
            }
            return null;
        }

        double toRelX(int px) { return imgW == 0 ? 0 : (px - offsetX) / (double) imgW; }
        double toRelY(int py) { return imgH == 0 ? 0 : (py - offsetY) / (double) imgH; }
        private int rx(double ratio) { return offsetX + (int) Math.round(imgW * ratio); }
        private int ry(double ratio) { return offsetY + (int) Math.round(imgH * ratio); }
        private int rw(double ratio) { return (int) Math.round(imgW * ratio); }
        private int rh(double ratio) { return (int) Math.round(imgH * ratio); }

        @Override
        public void doLayout() {
            double aspect = (designImage != null)
                    ? (designImage.getWidth() / (double) designImage.getHeight())
                    : (1398.0 / 960.0);

            if (getWidth() / (double) getHeight() > aspect) {
                imgH = getHeight();
                imgW = (int) (imgH * aspect);
            } else {
                imgW = getWidth();
                imgH = (int) (imgW / aspect);
            }
            offsetX = (getWidth() - imgW) / 2;
            offsetY = (getHeight() - imgH) / 2;

            idField.setBounds(rx(0.694), ry(0.426), rw(0.225), rh(0.056));
            passwordField.setBounds(rx(0.694), ry(0.526), rw(0.192), rh(0.056));
            togglePwdBtn.setBounds(rx(0.902), ry(0.536), rw(0.036), rh(0.056));
            loginButton.setBounds(rx(0.635), ry(0.640), rw(0.318), rh(0.095));
            demoFillBtn.setBounds(rx(0.680), ry(0.790), rw(0.230), rh(0.038));
            createAccountBtn.setBounds(rx(0.680), ry(CREATE_LINK_Y), rw(0.230), rh(0.034));

            int fontSize = Math.max(13, (int) (imgH * 0.022));
            Font f = new Font("Segoe UI", Font.PLAIN, fontSize);
            idField.setFont(f);
            passwordField.setFont(f);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(new Color(214, 234, 224));
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (designImage != null) {
                g2.drawImage(designImage, offsetX, offsetY, imgW, imgH, this);
            } else {
                g2.setColor(sketchLine);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("Please put 'login_design.png' in src/myloanpal/ and Clean & Build.", 50, 100);
                g2.dispose();
                return;
            }

            int sampleY1 = (int) (designImage.getHeight() * 0.422);
            int sampleY2 = (int) (designImage.getHeight() * 0.522);
            int sampleX  = (int) (designImage.getWidth()  * 0.720);
            int sampleW  = (int) (designImage.getWidth()  * 0.140);
            int sampleH  = Math.max(2, (int) (designImage.getHeight() * 0.006));

            g2.drawImage(designImage,
                    rx(0.692), ry(0.428), rx(0.922), ry(0.478),
                    sampleX, sampleY1, sampleX + sampleW, sampleY1 + sampleH, this);
            g2.drawImage(designImage,
                    rx(0.692), ry(0.528), rx(0.888), ry(0.578),
                    sampleX, sampleY2, sampleX + sampleW, sampleY2 + sampleH, this);

            if (isPasswordVisible) {
                g2.setColor(cardCreamBg);
                g2.fillRect(rx(0.903), ry(0.542), rw(0.034), rh(0.046));
                drawOpenEyeIcon(g2, rx(0.920), ry(0.565));
            }

            if (isLoginHovered || isLoginPressed) {
                g2.setColor(isLoginPressed ? new Color(0, 0, 0, 35) : new Color(255, 255, 255, 28));
                g2.fillRoundRect(rx(0.636), ry(0.641), rw(0.316), rh(0.093), rh(0.093), rh(0.093));
            }

            if (!errorMessage.isEmpty()) {
                g2.setColor(new Color(214, 72, 62));
                Font errFont = new Font("Segoe UI", Font.BOLD, Math.max(11, (int) (imgH * 0.016)));
                g2.setFont(errFont);
                int textW = g2.getFontMetrics().stringWidth(errorMessage);
                int centerX = rx(0.794) - textW / 2;
                g2.drawString(errorMessage, centerX, ry(0.618));
            }

            {
                int size = Math.max(11, (int) (imgH * 0.025));
                Font plain = new Font("Segoe UI", Font.PLAIN, size);
                Font bold = new Font("Segoe UI", Font.BOLD, size);
                String lead = "New here? ";
                String link = "Create an account";
                FontMetrics fmPlain = g2.getFontMetrics(plain);
                FontMetrics fmBold = g2.getFontMetrics(bold);
                int total = fmPlain.stringWidth(lead) + fmBold.stringWidth(link);
                int startX = rx(0.794) - total / 2;
                int baseY = ry(CREATE_LINK_Y + 0.0235);
                g2.setFont(plain);
                g2.setColor(new Color(110, 120, 114));
                g2.drawString(lead, startX, baseY);
                int linkX = startX + fmPlain.stringWidth(lead);
                g2.setFont(bold);
                g2.setColor(isCreateHovered ? new Color(30, 96, 80) : brandTeal);
                g2.drawString(link, linkX, baseY);
                if (isCreateHovered) {
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawLine(linkX, baseY + 3, linkX + fmBold.stringWidth(link), baseY + 3);
                }
            }

            for (int i = 0; i < particleCount; i++) {
                drawVectorParticle(g2, particles[i]);
            }

            g2.dispose();
        }

        private void drawOpenEyeIcon(Graphics2D g2, int cx, int cy) {
            g2.setColor(brandTeal);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new Arc2D.Double(cx - 8, cy - 4, 16, 8, 0, 180, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(cx - 8, cy - 4, 16, 8, 180, 180, Arc2D.OPEN));
            g2.fill(new Ellipse2D.Double(cx - 2.5, cy - 2.5, 5, 5));
        }

        private void drawVectorParticle(Graphics2D g2, SketchParticle sp) {
            int alpha = (int) Math.max(0, Math.min(255, sp.life * 255));
            Color c = new Color(sp.color.getRed(), sp.color.getGreen(), sp.color.getBlue(), alpha);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = (int) sp.x;
            int y = (int) sp.y;

            if (sp.type == 0) {
                g2.fill(new Ellipse2D.Double(x - 5, y, 7, 5));
                g2.drawLine(x + 1, y + 2, x + 1, y - 10);
                g2.drawLine(x + 1, y - 10, x + 6, y - 7);
            } else if (sp.type == 1) {
                g2.fill(new Ellipse2D.Double(x - 6, y - 4, 7, 7));
                g2.fill(new Ellipse2D.Double(x, y - 4, 7, 7));
                Path2D p = new Path2D.Double();
                p.moveTo(x - 6, y + 1);
                p.lineTo(x + 0.5, y + 8);
                p.lineTo(x + 7, y + 1);
                g2.fill(p);
            } else {
                g2.fill(new Ellipse2D.Double(x - 7, y - 7, 14, 14));
                g2.setColor(new Color(68, 58, 50, alpha));
                g2.draw(new Ellipse2D.Double(x - 7, y - 7, 14, 14));
            }
        }
    }

    private static class SketchParticle {
        double x, y, vx, vy;
        float life = 1.0f;
        int type;
        Color color;

        SketchParticle(double x, double y, double vx, double vy, int type, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.type = type; this.color = color;
        }
    }

    private class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) { this.hint = hint; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(hintGrey);
                g2.drawString(hint, 4, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 3);
                g2.dispose();
            }
        }
    }

    private class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) { this.hint = hint; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(hintGrey);
                g2.drawString(hint, 4, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 3);
                g2.dispose();
            }
        }
    }
}