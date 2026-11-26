
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MemberSearchBooksFrame extends JFrame {

    private int memberId;
    private JTextField searchField;
    private DefaultTableModel model;

    public MemberSearchBooksFrame(int memberId) {

        this.memberId = memberId;

        setTitle("Search Library Books");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Available Books");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        searchField = new JTextField(25);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        model = new DefaultTableModel(
            new String[]{
                "Book ID", "Title", "Author",
                "Category", "ISBN", "Available Copies"
            }, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(panel);

        searchButton.addActionListener(e -> searchBooks());
        searchField.addActionListener(e -> searchBooks());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            searchBooks();
        });

        searchBooks();
    }

    private void searchBooks() {

        model.setRowCount(0);

        String keyword = "%" + searchField.getText().trim() + "%";

        String sql =
            "SELECT id, title, author, category, isbn, available_copies " +
            "FROM books " +
            "WHERE available_copies > 0 " +
            "AND (title LIKE ? OR author LIKE ? " +
            "OR category LIKE ? OR isbn LIKE ?) " +
            "ORDER BY title";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, keyword);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getString("isbn"),
                        rs.getInt("available_copies")
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Search error: " + e.getMessage());
        }
    }
}
