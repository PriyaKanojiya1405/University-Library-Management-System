
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class IssueReturnFrame extends JFrame {

    private JTabbedPane tabs;

    private JComboBox<BookOption> bookCombo;
    private JComboBox<MemberOption> memberCombo;

    private JTable issuedTable;
    private DefaultTableModel issuedModel;

    private JTable recordsTable;
    private DefaultTableModel recordsModel;
    private JTextField searchField;

    public IssueReturnFrame() {
        this(0);
    }

    public IssueReturnFrame(int selectedTab) {

        setTitle("University Library - Issue and Return");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        tabs = new JTabbedPane();

        tabs.addTab("Issue Book", createIssuePanel());
        tabs.addTab("Return Book", createReturnPanel());
        tabs.addTab("Issue Records", createRecordsPanel());

        add(tabs);

        loadBooks();
        loadMembers();
        loadIssuedBooks();
        loadAllRecords();

        if (selectedTab >= 0 && selectedTab < tabs.getTabCount()) {
            tabs.setSelectedIndex(selectedTab);
        }
    }

    // ================= ISSUE BOOK PANEL =================

    private JPanel createIssuePanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 242, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Issue Book to Member");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        bookCombo = new JComboBox<>();
        memberCombo = new JComboBox<>();

        bookCombo.setFont(new Font("Arial", Font.PLAIN, 16));
        memberCombo.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton issueButton = createButton("Issue Book");
        JButton refreshButton = createButton("Refresh");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Select Book:"), gbc);

        gbc.gridx = 1;
        panel.add(bookCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Select Member:"), gbc);

        gbc.gridx = 1;
        panel.add(memberCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(issueButton, gbc);

        gbc.gridx = 1;
        panel.add(refreshButton, gbc);

        issueButton.addActionListener(e -> issueBook());

        refreshButton.addActionListener(e -> {
            loadBooks();
            loadMembers();
        });

        return panel;
    }

    // ================= RETURN BOOK PANEL =================

    private JPanel createReturnPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Currently Issued Books");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        issuedModel = new DefaultTableModel(
            new String[]{
                "Issue ID", "Book ID", "Member ID",
                "Book Title", "Member Name",
                "Issue Date", "Due Date"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        issuedTable = new JTable(issuedModel);
        issuedTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(issuedTable);

        JButton returnButton = createButton("Return Selected Book");
        JButton refreshButton = createButton("Refresh");

        JPanel bottom = new JPanel();
        bottom.add(returnButton);
        bottom.add(refreshButton);

        returnButton.addActionListener(e -> returnBook());

        refreshButton.addActionListener(e -> loadIssuedBooks());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ================= RECORDS PANEL =================

    private JPanel createRecordsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("All Book Issue Records");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        recordsModel = new DefaultTableModel(
            new String[]{
                "Issue ID", "Book ID", "Member ID",
                "Book Title", "Member Name",
                "Issue Date", "Due Date",
                "Return Date", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordsTable = new JTable(recordsModel);
        recordsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(recordsTable);

        searchField = new JTextField(20);

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(refreshButton);

        searchButton.addActionListener(e -> searchRecords());

        searchField.addActionListener(e -> searchRecords());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadAllRecords();
        });

        panel.add(heading, BorderLayout.NORTH);
        panel.add(top, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        // Use a proper vertical layout for heading, search and table.
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        main.add(heading, BorderLayout.NORTH);
        main.add(top, BorderLayout.CENTER);
        main.add(scrollPane, BorderLayout.SOUTH);

        // Give the records table most of the available space.
        JPanel recordsPanel = new JPanel(new BorderLayout(10, 10));
        recordsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        recordsPanel.add(heading, BorderLayout.NORTH);
        recordsPanel.add(top, BorderLayout.CENTER);
        recordsPanel.add(scrollPane, BorderLayout.SOUTH);

        // A vertical BoxLayout keeps the search area above the table.
        JPanel finalPanel = new JPanel();
        finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
        finalPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        scrollPane.setPreferredSize(new Dimension(950, 450));

        finalPanel.add(heading);
        finalPanel.add(Box.createVerticalStrut(12));
        finalPanel.add(top);
        finalPanel.add(Box.createVerticalStrut(12));
        finalPanel.add(scrollPane);

        return finalPanel;
    }

    // ================= ISSUE BOOK LOGIC =================

    private void issueBook() {

        BookOption book = (BookOption) bookCombo.getSelectedItem();
        MemberOption member = (MemberOption) memberCombo.getSelectedItem();

        if (book == null || member == null) {
            showError("Please select a book and a member.");
            return;
        }

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            con.setAutoCommit(false);

            int availableCopies;

            String stockSql =
                "SELECT available_copies FROM books WHERE id=? FOR UPDATE";

            try (PreparedStatement ps = con.prepareStatement(stockSql)) {

                ps.setInt(1, book.id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        showError("Book not found.");
                        return;
                    }

                    availableCopies = rs.getInt("available_copies");
                }
            }

            if (availableCopies <= 0) {
                con.rollback();
                showError("This book is currently unavailable.");
                return;
            }

            String duplicateSql =
                "SELECT COUNT(*) FROM book_issues " +
                "WHERE book_id=? AND member_id=? AND status='ISSUED'";

            try (PreparedStatement ps = con.prepareStatement(duplicateSql)) {

                ps.setInt(1, book.id);
                ps.setInt(2, member.id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        con.rollback();
                        showError("This member already has this book issued.");
                        return;
                    }
                }
            }

            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(14);

            String insertSql =
                "INSERT INTO book_issues " +
                "(book_id, member_id, issue_date, due_date, return_date, status) " +
                "VALUES (?, ?, ?, ?, NULL, 'ISSUED')";

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                ps.setInt(1, book.id);
                ps.setInt(2, member.id);
                ps.setDate(3, Date.valueOf(issueDate));
                ps.setDate(4, Date.valueOf(dueDate));

                ps.executeUpdate();
            }

            String updateStock =
                "UPDATE books SET available_copies=available_copies-1 " +
                "WHERE id=? AND available_copies>0";

            try (PreparedStatement ps = con.prepareStatement(updateStock)) {

                ps.setInt(1, book.id);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    showError("Could not update book stock.");
                    return;
                }
            }

            con.commit();

            JOptionPane.showMessageDialog(
                this,
                "Book issued successfully!\n" +
                "Book: " + book.title + "\n" +
                "Member: " + member.name + "\n" +
                "Issue Date: " + issueDate + "\n" +
                "Due Date: " + dueDate
            );

            loadBooks();
            loadIssuedBooks();
            loadAllRecords();

        } catch (Exception e) {

            rollback(con);
            showError("Error issuing book: " + e.getMessage());

        } finally {
            closeConnection(con);
        }
    }

    // ================= RETURN BOOK LOGIC =================

    private void returnBook() {

        int selectedRow = issuedTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select an issued book first.");
            return;
        }

        int issueId = Integer.parseInt(
            issuedModel.getValueAt(selectedRow, 0).toString()
        );

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            if (con == null) {
                showError("Database connection failed.");
                return;
            }

            con.setAutoCommit(false);

            int bookId;

            String selectSql =
                "SELECT book_id, status FROM book_issues " +
                "WHERE id=? FOR UPDATE";

            try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                ps.setInt(1, issueId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        showError("Issue record not found.");
                        return;
                    }

                    if (!"ISSUED".equals(rs.getString("status"))) {
                        con.rollback();
                        showError("This book has already been returned.");
                        return;
                    }

                    bookId = rs.getInt("book_id");
                }
            }

            String returnSql =
                "UPDATE book_issues " +
                "SET return_date=CURRENT_DATE, status='RETURNED' " +
                "WHERE id=? AND status='ISSUED'";

            try (PreparedStatement ps = con.prepareStatement(returnSql)) {

                ps.setInt(1, issueId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    showError("Could not update issue record.");
                    return;
                }
            }

            String stockSql =
                "UPDATE books SET available_copies=available_copies+1 " +
                "WHERE id=? AND available_copies<total_copies";

            try (PreparedStatement ps = con.prepareStatement(stockSql)) {

                ps.setInt(1, bookId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    showError("Could not update book stock. Transaction cancelled.");
                    return;
                }
            }

            con.commit();

            JOptionPane.showMessageDialog(
                this,
                "Book returned successfully!"
            );

            loadBooks();
            loadIssuedBooks();
            loadAllRecords();

        } catch (Exception e) {

            rollback(con);
            showError("Error returning book: " + e.getMessage());

        } finally {
            closeConnection(con);
        }
    }

    // ================= LOAD BOOKS =================

    private void loadBooks() {

        if (bookCombo == null) return;

        bookCombo.removeAllItems();

        String sql =
            "SELECT id, title, available_copies FROM books ORDER BY title";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                bookCombo.addItem(
                    new BookOption(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getInt("available_copies")
                    )
                );
            }

        } catch (Exception e) {
            showError("Error loading books: " + e.getMessage());
        }
    }

    // ================= LOAD MEMBERS =================

    private void loadMembers() {

        if (memberCombo == null) return;

        memberCombo.removeAllItems();

        String sql = "SELECT id, name FROM members ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                memberCombo.addItem(
                    new MemberOption(
                        rs.getInt("id"),
                        rs.getString("name")
                    )
                );
            }

        } catch (Exception e) {
            showError("Error loading members: " + e.getMessage());
        }
    }

    // ================= LOAD ISSUED BOOKS =================

    private void loadIssuedBooks() {

        if (issuedModel == null) return;

        issuedModel.setRowCount(0);

        String sql =
            "SELECT i.id, i.book_id, i.member_id, " +
            "b.title, m.name, i.issue_date, i.due_date " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.id " +
            "JOIN members m ON i.member_id=m.id " +
            "WHERE i.status='ISSUED' " +
            "ORDER BY i.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                issuedModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("book_id"),
                    rs.getInt("member_id"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date")
                });
            }

        } catch (Exception e) {
            showError("Error loading issued books: " + e.getMessage());
        }
    }

    // ================= LOAD ALL RECORDS =================

    private void loadAllRecords() {

        if (recordsModel == null) return;

        recordsModel.setRowCount(0);

        String sql =
            "SELECT i.id, i.book_id, i.member_id, " +
            "b.title, m.name, i.issue_date, i.due_date, " +
            "i.return_date, i.status " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.id " +
            "JOIN members m ON i.member_id=m.id " +
            "ORDER BY i.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                addRecordRow(rs);
            }

        } catch (Exception e) {
            showError("Error loading records: " + e.getMessage());
        }
    }

    // ================= SEARCH RECORDS =================

    private void searchRecords() {

        String keyword = searchField.getText().trim();

        recordsModel.setRowCount(0);

        String sql =
            "SELECT i.id, i.book_id, i.member_id, " +
            "b.title, m.name, i.issue_date, i.due_date, " +
            "i.return_date, i.status " +
            "FROM book_issues i " +
            "JOIN books b ON i.book_id=b.id " +
            "JOIN members m ON i.member_id=m.id " +
            "WHERE CAST(i.id AS CHAR) LIKE ? " +
            "OR b.title LIKE ? " +
            "OR m.name LIKE ? " +
            "OR i.status LIKE ? " +
            "ORDER BY i.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    addRecordRow(rs);
                }
            }

        } catch (Exception e) {
            showError("Error searching records: " + e.getMessage());
        }
    }

    // ================= ADD RECORD ROW =================

    private void addRecordRow(ResultSet rs) throws SQLException {

        recordsModel.addRow(new Object[]{
            rs.getInt("id"),
            rs.getInt("book_id"),
            rs.getInt("member_id"),
            rs.getString("title"),
            rs.getString("name"),
            rs.getDate("issue_date"),
            rs.getDate("due_date"),
            rs.getDate("return_date"),
            rs.getString("status")
        });
    }

    // ================= COMMON METHODS =================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(new Color(90, 50, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        return button;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Library Management System",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void rollback(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeConnection(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }

    // ================= COMBO BOX CLASSES =================

    private static class BookOption {

        int id;
        String title;
        int available;

        BookOption(int id, String title, int available) {
            this.id = id;
            this.title = title;
            this.available = available;
        }

        @Override
        public String toString() {
            return title + " (Available: " + available + ")";
        }
    }

    private static class MemberOption {

        int id;
        String name;

        MemberOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }
}
