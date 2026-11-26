
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ManageBooksFrame extends JFrame {

    private JTable bookTable;
    private DefaultTableModel model;
    private JTextField searchField;

    public ManageBooksFrame() {

        setTitle("University Library - Manage Books");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
        mainPanel.setBackground(new Color(245, 242, 255));

        // HEADING
        JLabel heading = new JLabel("Manage Books");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(75, 35, 150));

        // SEARCH PANEL
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // TABLE
        String[] columns = {
            "ID",
            "Title",
            "Author",
            "Category",
            "ISBN",
            "Total Copies",
            "Available Copies"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(model);
        bookTable.setRowHeight(28);
        bookTable.setFont(new Font("Arial", Font.PLAIN, 14));
        bookTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        bookTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(bookTable);

        // ACTION BUTTONS
        JButton addButton = createButton("Add Book");
        JButton updateButton = createButton("Update Book");
        JButton deleteButton = createButton("Delete Book");

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 10)
        );
        buttonPanel.setOpaque(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadBooks();
        });
        searchButton.addActionListener(e -> searchBooks());

        searchField.addActionListener(e -> searchBooks());

        loadBooks();
    }

    // BUTTON DESIGN
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(90, 50, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // LOAD ALL BOOKS
    private void loadBooks() {

        model.setRowCount(0);

        String sql =
            "SELECT id, title, author, category, isbn, " +
            "total_copies, available_copies FROM books ORDER BY id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    addRow(rs);
                }
            }

        } catch (Exception ex) {
            showError("Error loading books: " + ex.getMessage());
        }
    }

    // ADD ROW TO TABLE
    private void addRow(ResultSet rs) throws SQLException {

        model.addRow(new Object[] {
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("category"),
            rs.getString("isbn"),
            rs.getInt("total_copies"),
            rs.getInt("available_copies")
        });
    }

    // ADD BOOK
    private void addBook() {

        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField category = new JTextField();
        JTextField isbn = new JTextField();
        JTextField copies = new JTextField();

        Object[] fields = {
            "Book Title:", title,
            "Author:", author,
            "Category:", category,
            "ISBN:", isbn,
            "Total Copies:", copies
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Add New Book",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String bookTitle = title.getText().trim();
        String bookAuthor = author.getText().trim();
        String bookCategory = category.getText().trim();
        String bookIsbn = isbn.getText().trim();

        if (bookTitle.isEmpty() || bookAuthor.isEmpty()
            || bookCategory.isEmpty() || bookIsbn.isEmpty()
            || copies.getText().trim().isEmpty()) {

            showError("Please fill all fields!");
            return;
        }

        try {

            int totalCopies = Integer.parseInt(
                copies.getText().trim()
            );

            if (totalCopies <= 0) {
                showError("Copies must be greater than zero!");
                return;
            }

            String sql =
                "INSERT INTO books " +
                "(title, author, category, isbn, total_copies, available_copies) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    showError("Database connection failed!");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, bookTitle);
                    ps.setString(2, bookAuthor);
                    ps.setString(3, bookCategory);
                    ps.setString(4, bookIsbn);
                    ps.setInt(5, totalCopies);
                    ps.setInt(6, totalCopies);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(
                        this, "Book added successfully!"
                    );

                    loadBooks();
                }
            }

        } catch (NumberFormatException ex) {
            showError("Enter a valid number for copies!");

        } catch (Exception ex) {
            showError("Error adding book: " + ex.getMessage());
        }
    }

    // UPDATE BOOK
    private void updateBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a book to update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField title = new JTextField(
            model.getValueAt(row, 1).toString()
        );
        JTextField author = new JTextField(
            model.getValueAt(row, 2).toString()
        );
        JTextField category = new JTextField(
            model.getValueAt(row, 3).toString()
        );
        JTextField isbn = new JTextField(
            model.getValueAt(row, 4).toString()
        );
        JTextField total = new JTextField(
            model.getValueAt(row, 5).toString()
        );

        Object[] fields = {
            "Book Title:", title,
            "Author:", author,
            "Category:", category,
            "ISBN:", isbn,
            "Total Copies:", total
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Update Book",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String bookTitle = title.getText().trim();
        String bookAuthor = author.getText().trim();
        String bookCategory = category.getText().trim();
        String bookIsbn = isbn.getText().trim();

        if (bookTitle.isEmpty() || bookAuthor.isEmpty()
            || bookCategory.isEmpty() || bookIsbn.isEmpty()
            || total.getText().trim().isEmpty()) {

            showError("Please fill all fields!");
            return;
        }

        try {

            int totalCopies = Integer.parseInt(
                total.getText().trim()
            );

            int availableCopies = (int) model.getValueAt(row, 6);

            int issuedCopies =
                (int) model.getValueAt(row, 5) - availableCopies;

            if (totalCopies <= 0 || totalCopies < issuedCopies) {
                showError(
                    "Total copies cannot be less than issued copies!"
                );
                return;
            }

            int newAvailableCopies = totalCopies - issuedCopies;

            String sql =
                "UPDATE books SET title=?, author=?, category=?, " +
                "isbn=?, total_copies=?, available_copies=? WHERE id=?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    showError("Database connection failed!");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, bookTitle);
                    ps.setString(2, bookAuthor);
                    ps.setString(3, bookCategory);
                    ps.setString(4, bookIsbn);
                    ps.setInt(5, totalCopies);
                    ps.setInt(6, newAvailableCopies);
                    ps.setInt(7, id);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(
                        this, "Book updated successfully!"
                    );

                    loadBooks();
                }
            }

        } catch (NumberFormatException ex) {
            showError("Enter a valid number for copies!");

        } catch (Exception ex) {
            showError("Error updating book: " + ex.getMessage());
        }
    }

    // DELETE BOOK
    private void deleteBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a book to delete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this book?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM books WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int deleted = ps.executeUpdate();

                if (deleted > 0) {
                    JOptionPane.showMessageDialog(
                        this, "Book deleted successfully!"
                    );
                    loadBooks();
                } else {
                    showError("Book not found!");
                }
            }

        } catch (SQLIntegrityConstraintViolationException ex) {
            showError(
                "This book has issue records and cannot be deleted."
            );

        } catch (Exception ex) {
            showError("Error deleting book: " + ex.getMessage());
        }
    }

    // SEARCH BOOKS
    private void searchBooks() {

        String keyword = searchField.getText().trim();

        model.setRowCount(0);

        String sql =
            "SELECT id, title, author, category, isbn, " +
            "total_copies, available_copies FROM books " +
            "WHERE title LIKE ? OR author LIKE ? " +
            "OR category LIKE ? OR isbn LIKE ? ORDER BY id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                ps.setString(1, search);
                ps.setString(2, search);
                ps.setString(3, search);
                ps.setString(4, search);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        addRow(rs);
                    }
                }
            }

        } catch (Exception ex) {
            showError("Search error: " + ex.getMessage());
        }
    }

    // ERROR MESSAGE
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Library Management",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
