package com.minicloud.swing;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * MiniCloud Java Swing Login — Launch this as a standalone app
 * or as a companion to the Spring Boot backend.
 * Run: javac LoginFrame.java && java com.minicloud.swing.LoginFrame
 */
public class LoginFrame extends JFrame {

    // ── Palette ────────────────────────────────────────────────
    private static final Color BG_DARK     = new Color(13, 17, 23);
    private static final Color BG_CARD     = new Color(22, 27, 34);
    private static final Color BG_INPUT    = new Color(33, 38, 45);
    private static final Color ORANGE      = new Color(255, 153, 0);
    private static final Color ORANGE_DIM  = new Color(180, 100, 0);
    private static final Color TEXT_PRI    = new Color(230, 237, 243);
    private static final Color TEXT_SEC    = new Color(139, 148, 158);
    private static final Color BORDER_COL  = new Color(48, 54, 61);
    private static final Color ERR_COL     = new Color(248, 81, 73);
    private static final Color SUCCESS_COL = new Color(63, 185, 80);
    private static final Color GREEN_GLOW  = new Color(63, 185, 80, 60);

    private static final String API_URL = "http://localhost:8080/api/auth/login";

    private JTextField      usernameField;
    private JPasswordField  passwordField;
    private JButton         loginBtn;
    private JLabel          statusLabel;
    private JCheckBox       showPasswordBox;
    private boolean         isLoading = false;

    public LoginFrame() {
        super("MiniCloud — Sign In");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setBackground(BG_DARK);

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        buildUI();
    }

    private void buildUI() {
        // Root panel
        GradientPanel root = new GradientPanel();
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        // Card panel
        RoundedPanel card = new RoundedPanel(20, BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 44, 40, 44));
        card.setPreferredSize(new Dimension(400, 520));

        // ── Logo row ──────────────────────────────────────────
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logoRow.setOpaque(false);

        JLabel logoIcon = new JLabel(createCloudIcon());
        JLabel logoText = new JLabel("MiniCloud");
        logoText.setFont(new Font("Monospaced", Font.BOLD, 26));
        logoText.setForeground(ORANGE);

        logoRow.add(logoIcon);
        logoRow.add(logoText);

        // ── Subtitle ─────────────────────────────────────────
        JLabel subtitle = new JLabel("Private Cloud Console");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SEC);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Divider ──────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COL);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // ── Sign-in heading ───────────────────────────────────
        JLabel heading = new JLabel("Sign in to your account");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(TEXT_PRI);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Username ─────────────────────────────────────────
        JLabel userLabel = makeLabel("Username");
        usernameField = makeTextField("Enter your username");
        usernameField.setText("admin");

        // ── Password ─────────────────────────────────────────
        JLabel passLabel = makeLabel("Password");
        passwordField = new JPasswordField();
        styleInput(passwordField);
        passwordField.setText("minicloud123");

        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setOpaque(false);
        showPasswordBox.setForeground(TEXT_SEC);
        showPasswordBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPasswordBox.setFocusPainted(false);
        showPasswordBox.addActionListener(e -> {
            if (showPasswordBox.isSelected()) passwordField.setEchoChar((char) 0);
            else passwordField.setEchoChar('•');
        });

        // ── Status label ─────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(ERR_COL);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Login button ──────────────────────────────────────
        loginBtn = new JButton("Sign In");
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginBtn.setBackground(ORANGE);
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setPreferredSize(new Dimension(310, 44));

        loginBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (!isLoading) loginBtn.setBackground(ORANGE_DIM); }
            public void mouseExited(MouseEvent e)  { if (!isLoading) loginBtn.setBackground(ORANGE); }
        });
        loginBtn.addActionListener(e -> doLogin());

        // Enter key on fields
        ActionListener enterLogin = e -> doLogin();
        usernameField.addActionListener(enterLogin);
        passwordField.addActionListener(enterLogin);

        // ── Open browser link ─────────────────────────────────
        JLabel browserLink = new JLabel("<html><a href='#' style='color:#ff9900;'>Open Console in Browser ↗</a></html>");
        browserLink.setFont(new Font("SansSerif", Font.PLAIN, 12));
        browserLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        browserLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        browserLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                try { Desktop.getDesktop().browse(new URI("http://localhost:8080")); }
                catch (Exception ex) { showStatus("Could not open browser", false); }
            }
        });

        // ── Credentials hint ─────────────────────────────────
        JLabel hint = new JLabel("Default: admin / minicloud123");
        hint.setFont(new Font("Monospaced", Font.PLAIN, 11));
        hint.setForeground(new Color(80, 90, 100));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Assemble card ─────────────────────────────────────
        card.add(centered(logoRow));
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(sep);
        card.add(Box.createVerticalStrut(22));
        card.add(heading);
        card.add(Box.createVerticalStrut(24));
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));
        card.add(showPasswordBox);
        card.add(Box.createVerticalStrut(6));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(browserLink);
        card.add(Box.createVerticalStrut(8));
        card.add(hint);

        root.add(card);
    }

    // ── Login logic ───────────────────────────────────────────

    private void doLogin() {
        if (isLoading) return;
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Username and password are required", false);
            return;
        }

        isLoading = true;
        loginBtn.setText("Signing in…");
        loginBtn.setEnabled(false);
        statusLabel.setText(" ");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return callLoginApi(username, password);
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    if (result.startsWith("OK:")) {
                        String token = result.substring(3);
                        showStatus("✓ Login successful! Opening console…", true);
                        Timer t = new Timer(1000, e -> {
                            openBrowser(token);
                            dispose();
                        });
                        t.setRepeats(false);
                        t.start();
                    } else {
                        showStatus(result, false);
                    }
                } catch (Exception e) {
                    showStatus("Connection failed. Is the server running?", false);
                } finally {
                    isLoading = false;
                    loginBtn.setText("Sign In");
                    loginBtn.setEnabled(true);
                    loginBtn.setBackground(ORANGE);
                }
            }
        };
        worker.execute();
    }

    private String callLoginApi(String username, String password) {
        try {
            URL url = new URI(API_URL).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoOutput(true);

            String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            InputStream is = (status == 200) ? conn.getInputStream() : conn.getErrorStream();
            String response = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            if (status == 200) {
                // Extract token from JSON (simple parse)
                int idx = response.indexOf("\"token\":\"");
                if (idx >= 0) {
                    String sub = response.substring(idx + 9);
                    String token = sub.substring(0, sub.indexOf('"'));
                    return "OK:" + token;
                }
                return "Login failed: unexpected response";
            } else {
                if (response.contains("Invalid credentials")) return "Invalid username or password";
                return "Login failed (HTTP " + status + ")";
            }
        } catch (ConnectException e) {
            return "Cannot connect to server at localhost:8080";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private void openBrowser(String token) {
        try {
            String url = "http://localhost:8080/index.html?token=" + token;
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            showStatus("Could not open browser automatically", false);
        }
    }

    // ── UI helpers ────────────────────────────────────────────

    private void showStatus(String msg, boolean success) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(msg);
            statusLabel.setForeground(success ? SUCCESS_COL : ERR_COL);
        });
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_SEC);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField f = new JTextField(placeholder);
        styleInput(f);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(TEXT_PRI); } }
            public void focusLost(FocusEvent e)   { if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(TEXT_SEC); } }
        });
        return f;
    }

    private void styleInput(JComponent c) {
        c.setBackground(BG_INPUT);
        c.setForeground(TEXT_PRI);
        c.setCaretColor(ORANGE);
        c.setFont(new Font("Monospaced", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COL, 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }

    private JPanel centered(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false);
        p.add(c);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    private ImageIcon createCloudIcon() {
        int sz = 32;
        var img = new java.awt.image.BufferedImage(sz, sz, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(ORANGE);
        g.fillOval(4, 12, 14, 14);
        g.fillOval(10, 8, 16, 16);
        g.fillOval(16, 12, 14, 14);
        g.fillRect(4, 18, 26, 8);
        g.dispose();
        return new ImageIcon(img);
    }

    // ── Custom panels ─────────────────────────────────────────

    static class GradientPanel extends JPanel {
        GradientPanel() { setLayout(new GridBagLayout()); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, new Color(13,17,23), getWidth(), getHeight(), new Color(20,25,40)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            // Subtle grid lines
            g2.setColor(new Color(255,255,255,8));
            for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
        }
    }

    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;
        RoundedPanel(int radius, Color bg) {
            this.radius = radius; this.bg = bg;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // Shadow
            g2.setColor(new Color(0,0,0,80));
            g2.fill(new RoundRectangle2D.Float(4, 6, getWidth()-6, getHeight()-6, radius, radius));
            // Card
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-4, getHeight()-4, radius, radius));
            // Border
            g2.setColor(new Color(48,54,61));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-5, getHeight()-5, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Entry point ───────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
