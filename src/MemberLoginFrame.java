
import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class MemberLoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public MemberLoginFrame() {

        setTitle("Member Login - University Library");
        setSize(500, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(245, 242, 255));

        JLabel title = new JLabel("Member Login");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(75, 35, 150));
        title.setBounds(145, 35, 250, 40);

        JLabel subtitle = new JLabel("Login to your library account");
        subtitle.setBounds(145, 80, 250, 25);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setBounds(80, 135, 150, 25);

        emailField = new JTextField();
        emailField.setBounds(80, 165, 340, 35);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(80, 215, 150, 25);

        passwordField = new JPasswordField();
        passwordField.setBounds(80, 245, 340, 35);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(170, 305, 160, 38);
        loginButton.setBackground(new Color(90, 50, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        JButton backButton = new JButton("Back");
        backButton.setBounds(170, 350, 160, 30);

        loginButton.addActionListener(e -> loginMember());
        passwordField.addActionListener(e -> loginMember());

        backButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        panel.add(title);
        panel.add(subtitle);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(backButton);

        add(panel);
    }

    private void loginMember() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Enter email and password!"
            );
            return;
        }

        String sql =
            "SELECT id, name, password_hash, status " +
            "FROM members WHERE email=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String status = rs.getString("status");

                        if (!"ACTIVE".equals(status)) {
                            JOptionPane.showMessageDialog(
                                this,
                                "Your library account is inactive. " +
                                "Please contact the administrator."
                            );
                            return;
                        }

                        String hash = rs.getString("password_hash");

                        if (hash != null &&
                            PasswordUtil.verifyPassword(password, hash)) {

                            int memberId = rs.getInt("id");
                            String memberName = rs.getString("name");

                            new MemberDashboard(
                                memberId, memberName
                            ).setVisible(true);

                            dispose();

                        } else {
                            JOptionPane.showMessageDialog(
                                this, "Invalid email or password!"
                            );
                        }

                    } else {
                        JOptionPane.showMessageDialog(
                            this, "Invalid email or password!"
                        );
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this, "Login error: " + ex.getMessage()
            );
        }
    }
}
