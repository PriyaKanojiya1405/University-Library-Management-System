
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ManageMembersFrame extends JFrame {

    private JTable memberTable;
    private DefaultTableModel model;
    private JTextField searchField;

    public ManageMembersFrame() {

        setTitle("University Library - Manage Members");
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 242, 255));

        JLabel heading = new JLabel("Manage Members");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(75, 35, 150));

        searchField = new JTextField(18);

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");

        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "ID", "Name", "Email", "Phone", "Joined On", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        memberTable = new JTable(model);
        memberTable.setRowHeight(28);
        memberTable.setFont(new Font("Arial", Font.PLAIN, 14));
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(memberTable);

        JButton addButton = createButton("Add Member");
        JButton updateButton = createButton("Update Member");
        JButton statusButton = createButton("Activate / Deactivate");

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 10)
        );
        buttonPanel.setOpaque(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(statusButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        addButton.addActionListener(e -> addMember());
        updateButton.addActionListener(e -> updateMember());
        statusButton.addActionListener(e -> toggleMemberStatus());

        searchButton.addActionListener(e -> searchMembers());
        searchField.addActionListener(e -> searchMembers());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadMembers();
        });

        loadMembers();
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(90, 50, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        return button;
    }

    // LOAD MEMBERS
    private void loadMembers() {

        model.setRowCount(0);

        String sql =
            "SELECT id, name, email, phone, joined_on, status " +
            "FROM members ORDER BY id";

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
            showError("Error loading members: " + ex.getMessage());
        }
    }

    // ADD TABLE ROW
    private void addRow(ResultSet rs) throws SQLException {

        model.addRow(new Object[] {
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getDate("joined_on"),
            rs.getString("status")
        });
    }

    // ADD MEMBER
    private void addMember() {

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        Object[] fields = {
            "Member Name:", nameField,
            "Email:", emailField,
            "Phone:", phoneField,
            "Password:", passwordField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Add New Member",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password.isEmpty()) {
            showError("Please fill all fields!");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Enter a valid email address!");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            showError("Phone number must contain 10 digits!");
            return;
        }

        if (password.length() < 6) {
            showError("Password must contain at least 6 characters!");
            return;
        }

        try {

            String passwordHash = PasswordUtil.hashPassword(password);

            String sql =
                "INSERT INTO members " +
                "(name, email, phone, joined_on, password_hash) " +
                "VALUES (?, ?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    showError("Database connection failed!");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, phone);
                    ps.setDate(4, Date.valueOf(LocalDate.now()));
                    ps.setString(5, passwordHash);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(
                        this, "Member added successfully!"
                    );

                    loadMembers();
                }
            }

        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("This email or phone may already exist!");

        } catch (Exception ex) {
            showError("Error adding member: " + ex.getMessage());
        }
    }

    // UPDATE MEMBER
    private void updateMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a member to update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField nameField =
            new JTextField(model.getValueAt(row, 1).toString());

        JTextField emailField =
            new JTextField(model.getValueAt(row, 2).toString());

        JTextField phoneField =
            new JTextField(model.getValueAt(row, 3).toString());

        Object[] fields = {
            "Member Name:", nameField,
            "Email:", emailField,
            "Phone:", phoneField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Update Member",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showError("Please fill all fields!");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Enter a valid email address!");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            showError("Phone number must contain 10 digits!");
            return;
        }

        String sql =
            "UPDATE members SET name=?, email=?, phone=? WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setInt(4, id);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Member updated successfully!"
                );

                loadMembers();
            }

        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("This email or phone may already exist!");

        } catch (Exception ex) {
            showError("Error updating member: " + ex.getMessage());
        }
    }

    // ACTIVATE / DEACTIVATE MEMBER
    private void toggleMemberStatus() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a member!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String currentStatus = model.getValueAt(row, 5).toString();

        String newStatus = currentStatus.equals("ACTIVE")
            ? "INACTIVE" : "ACTIVE";

        String action = newStatus.equals("ACTIVE")
            ? "activate" : "deactivate";

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to " + action + " this member?",
            "Confirm Status Change",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "UPDATE members SET status=? WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, newStatus);
                ps.setInt(2, id);

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Member " + newStatus.toLowerCase()
                            + " successfully!"
                    );

                    loadMembers();
                }
            }

        } catch (Exception ex) {
            showError("Error changing member status: " + ex.getMessage());
        }
    }

    // SEARCH MEMBERS
    private void searchMembers() {

        String keyword = searchField.getText().trim();

        model.setRowCount(0);

        String sql =
            "SELECT id, name, email, phone, joined_on, status " +
            "FROM members " +
            "WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? " +
            "ORDER BY id";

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

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Library Management",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
