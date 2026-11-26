
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final Color purple = new Color(125, 35, 205);
    private final Color darkText = new Color(45, 30, 65);

    public LoginFrame() {

        setTitle("University Library Management System");
        setSize(1150, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new GridLayout(1, 2));
        main.setBackground(Color.WHITE);

        // LEFT LOGIN PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(65, 55, 45, 55));

        JLabel heading = new JLabel("Admin Login");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(darkText);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Welcome back! Please login to continue."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(115, 105, 130));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(heading);
        leftPanel.add(Box.createVerticalStrut(12));
        leftPanel.add(subtitle);
        leftPanel.add(Box.createVerticalStrut(38));

        // EMAIL FIELD
        emailField = new PlaceholderTextField(
            "Enter your email address"
        );

        styleTextField(emailField);

        leftPanel.add(emailField);
        leftPanel.add(Box.createVerticalStrut(20));

        // PASSWORD FIELD
        passwordField = new PlaceholderPasswordField(
            "Enter your password"
        );

        styleTextField(passwordField);

        leftPanel.add(passwordField);
        leftPanel.add(Box.createVerticalStrut(22));

        // LOGIN BUTTON
        GradientButton loginButton = new GradientButton("LOGIN");
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginButton.setPreferredSize(new Dimension(400, 48));

        loginButton.addActionListener(e -> loginAdmin());
        passwordField.addActionListener(e -> loginAdmin());

        leftPanel.add(loginButton);
        leftPanel.add(Box.createVerticalStrut(55));

        // MEMBER LOGIN
        JPanel memberPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        memberPanel.setBackground(Color.WHITE);
        memberPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        memberPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel memberText = new JLabel(
            "Are you a library member?  "
        );

        memberText.setFont(new Font("Arial", Font.PLAIN, 13));
        memberText.setForeground(new Color(110, 100, 125));

        JButton memberButton = new JButton("Member Login");

        memberButton.setFont(new Font("Arial", Font.BOLD, 13));
        memberButton.setForeground(purple);
        memberButton.setBorderPainted(false);
        memberButton.setContentAreaFilled(false);
        memberButton.setFocusPainted(false);
        memberButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        memberButton.addActionListener(e -> {
            new MemberLoginFrame().setVisible(true);
            dispose();
        });

        memberPanel.add(memberText);
        memberPanel.add(memberButton);

        leftPanel.add(memberPanel);
        leftPanel.add(Box.createVerticalGlue());

        // RIGHT IMAGE PANEL
        ImagePanel rightPanel = new ImagePanel();
        rightPanel.setLayout(null);

        JLabel welcome = new JLabel(
            "<html><div style='text-align:right'>Welcome<br>Back!</div></html>"
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 42));
        welcome.setForeground(Color.WHITE);
        welcome.setHorizontalAlignment(SwingConstants.RIGHT);
        welcome.setBounds(100, 65, 380, 110);

        JLabel library = new JLabel("University Library");

        library.setFont(new Font("Arial", Font.BOLD, 22));
        library.setForeground(Color.WHITE);
        library.setHorizontalAlignment(SwingConstants.RIGHT);
        library.setBounds(90, 195, 390, 40);

        JLabel description = new JLabel(
            "<html><div style='text-align:right'>" +
            "Explore knowledge, discover books and make learning<br>" +
            "easier." +
            "</div></html>"
        );

        description.setFont(new Font("Arial", Font.PLAIN, 14));
        description.setForeground(Color.WHITE);
        description.setHorizontalAlignment(SwingConstants.RIGHT);
        description.setBounds(80, 245, 400, 55);

        rightPanel.add(welcome);
        rightPanel.add(library);
        rightPanel.add(description);

        main.add(leftPanel);
        main.add(rightPanel);

        add(main);
    }

    // TEXT FIELD STYLE
    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(new Color(235, 241, 253));
        field.setForeground(Color.BLACK);
        field.setCaretColor(purple);

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(215, 210, 230), 1
            ),
            new EmptyBorder(10, 15, 10, 15)
        ));

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        field.setPreferredSize(new Dimension(400, 48));
    }

    // EMAIL PLACEHOLDER
    class PlaceholderTextField extends JTextField {

        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (getText().isEmpty() && !hasFocus()) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(new Color(145, 140, 155));
                g2.setFont(getFont());

                FontMetrics fm = g2.getFontMetrics();
                Insets insets = getInsets();

                int y = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }

    // PASSWORD PLACEHOLDER
    class PlaceholderPasswordField extends JPasswordField {

        private final String placeholder;

        PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (getPassword().length == 0 && !hasFocus()) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(new Color(145, 140, 155));
                g2.setFont(getFont());

                FontMetrics fm = g2.getFontMetrics();
                Insets insets = getInsets();

                int y = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }

    // GRADIENT BUTTON
    class GradientButton extends JButton {

        GradientButton(String text) {
            super(text);

            setFont(new Font("Arial", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(125, 35, 205),
                getWidth(), getHeight(), new Color(190, 45, 210)
            );

            g2.setPaint(gradient);
            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 35, 35
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // RIGHT SIDE IMAGE PANEL
    class ImagePanel extends JPanel {

        private BufferedImage image;

        ImagePanel() {

            try {

                String[] paths = {
                    "../web/university.jpg",
                    "web/university.jpg",
                    "university.jpg"
                };

                for (String path : paths) {

                    File file = new File(path);

                    if (file.exists()) {
                        image = ImageIO.read(file);
                        break;
                    }
                }

            } catch (Exception e) {
                System.out.println(
                    "Image could not be loaded: " + e.getMessage()
                );
            }
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            int w = getWidth();
            int h = getHeight();

            if (image != null) {
                g2.drawImage(image, 0, 0, w, h, this);
            } else {
                g2.setColor(new Color(115, 95, 190));
                g2.fillRect(0, 0, w, h);
            }

            // PURPLE OVERLAY
            g2.setColor(new Color(75, 55, 170, 115));
            g2.fillRect(0, 0, w, h);

            // DIAGONAL WHITE BOTTOM
            Polygon polygon = new Polygon();

            polygon.addPoint(0, h - 65);
            polygon.addPoint(w, h - 30);
            polygon.addPoint(w, h);
            polygon.addPoint(0, h);

            g2.setColor(Color.WHITE);
            g2.fillPolygon(polygon);

            g2.dispose();
        }
    }

    // ADMIN LOGIN
    private void loginAdmin() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Enter email and password!"
            );

            return;
        }

        String sql =
            "SELECT id, name, password_hash FROM admins WHERE email=?";

        try (java.sql.Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(
                    this, "Database connection failed!"
                );

                return;
            }

            try (java.sql.PreparedStatement ps =
                    con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (java.sql.ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && PasswordUtil.verifyPassword(
                        password, rs.getString("password_hash"))) {

                        String adminName = rs.getString("name");

                        new AdminDashboard(adminName).setVisible(true);
                        dispose();

                    } else {

                        JOptionPane.showMessageDialog(
                            this, "Invalid email or password!"
                        );
                    }
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this, "Error: " + ex.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new LoginFrame().setVisible(true)
        );
    }
}
