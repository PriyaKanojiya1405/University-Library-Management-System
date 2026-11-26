
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MyBooksFrame extends JFrame {

    private int memberId;
    private DefaultTableModel model;

    public MyBooksFrame(int memberId) {

        this.memberId = memberId;

        setTitle("My Issued Books");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("My Issued Books");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        model = new DefaultTableModel(
            new String[]{
                "Issue ID", "Book Title", "Author",
                "Issue Date", "Due Date", "Status"
            }, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(27);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadBooks());

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(panel);

        loadBooks();
    }

    private void loadBooks() {

        model.setRowCount(0);

        String sql =
            "SELECT i.id, b.title, b.author, " +
            "i.issue_date, i.due_date, i.status " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.id " +
            "WHERE i.member_id=? " +
            "ORDER BY i.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDate("issue_date"),
                        rs.getDate("due_date"),
                        rs.getString("status")
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading books: " + e.getMessage());
        }
    }
}
