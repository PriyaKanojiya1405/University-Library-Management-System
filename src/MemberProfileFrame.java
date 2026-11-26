
import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class MemberProfileFrame extends JFrame {

    private int memberId;

    public MemberProfileFrame(int memberId) {

        this.memberId = memberId;

        setTitle("My Library Profile");
        setSize(550, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 242, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("My Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(75, 35, 150));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(30));

        loadProfile(panel);

        add(panel);
    }

    private void loadProfile(JPanel panel) {

        String sql =
            "SELECT name, email, phone, joined_on " +
            "FROM members WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    addField(panel, "Member ID", String.valueOf(memberId));
                    addField(panel, "Full Name", rs.getString("name"));
                    addField(panel, "Email Address", rs.getString("email"));
                    addField(panel, "Phone Number", rs.getString("phone"));
                    addField(panel, "Joined On",
                        String.valueOf(rs.getDate("joined_on")));
                } else {
                    addField(panel, "Profile", "Member not found");
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                "Error loading profile: " + e.getMessage());
        }
    }

    private void addField(JPanel panel, String label, String value) {

        JLabel field = new JLabel(
            label + " : " + (value == null ? "Not available" : value)
        );

        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setForeground(new Color(55, 45, 80));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(field);
        panel.add(Box.createVerticalStrut(20));
    }
}
