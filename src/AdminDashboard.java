
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class AdminDashboard extends JFrame {

    private final Color PURPLE = new Color(105, 76, 205);
    private final Color DARK_PURPLE = new Color(48, 35, 105);
    private final Color SIDEBAR_PURPLE = new Color(57, 42, 120);
    private final Color BG = new Color(246, 247, 252);
    private final Color TEXT = new Color(42, 43, 65);
    private final Color MUTED = new Color(135, 137, 155);

    private JLabel booksValue;
    private JLabel availableValue;
    private JLabel membersValue;
    private JLabel issuedValue;

    private String adminName;

    public AdminDashboard(String adminName) {

        this.adminName = adminName;

        setTitle("University Library Management System");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        main.add(createSidebar(), BorderLayout.WEST);
        main.add(createMainContent(), BorderLayout.CENTER);

        add(main);

        refreshStatistics();
    }

    // SIDEBAR

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(SIDEBAR_PURPLE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 17, 22, 17));

        JLabel logo = new JLabel("LIBRARY");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("MANAGEMENT SYSTEM");
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        logoSub.setForeground(new Color(195, 185, 235));
        logoSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(logoSub);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuLabel.setForeground(new Color(180, 170, 220));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(15));

        addNavButton(sidebar, "Dashboard", true, () -> {
            refreshStatistics();
        });

        addNavButton(sidebar, "Manage Books", false, () -> {
            new ManageBooksFrame().setVisible(true);
        });

        addNavButton(sidebar, "Manage Members", false, () -> {
            new ManageMembersFrame().setVisible(true);
        });

        addNavButton(sidebar, "Issue Book", false, () -> {
            new IssueReturnFrame(0).setVisible(true);
        });

        addNavButton(sidebar, "Return Book", false, () -> {
            new IssueReturnFrame(1).setVisible(true);
        });

        addNavButton(sidebar, "Issued Books", false, () -> {
            new IssueReturnFrame(2).setVisible(true);
        });

        addNavButton(sidebar, "Search Books", false, () -> {
            new ManageBooksFrame().setVisible(true);
        });

        sidebar.add(Box.createVerticalGlue());

        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));
        adminPanel.setBackground(new Color(70, 54, 137));
        adminPanel.setBorder(new EmptyBorder(14, 14, 14, 14));
        adminPanel.setMaximumSize(new Dimension(220, 75));
        adminPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel adminLabel = new JLabel("LOGGED IN AS");
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        adminLabel.setForeground(new Color(195, 185, 235));

        JLabel nameLabel = new JLabel(adminName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(Color.WHITE);

        adminPanel.add(adminLabel);
        adminPanel.add(Box.createVerticalStrut(5));
        adminPanel.add(nameLabel);

        sidebar.add(adminPanel);
        sidebar.add(Box.createVerticalStrut(13));

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(220, 43));
        logout.setPreferredSize(new Dimension(220, 43));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(205, 66, 91));
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logout.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        sidebar.add(logout);

        return sidebar;
    }

    private void addNavButton(
        JPanel sidebar,
        String text,
        boolean active,
        Runnable action
    ) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(220, 46));
        button.setPreferredSize(new Dimension(220, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);

        button.setBackground(active ? PURPLE : SIDEBAR_PURPLE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(0, 13, 0, 5));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (!active) {
            button.addMouseListener(new MouseAdapter() {

                public void mouseEntered(MouseEvent e) {
                    button.setBackground(new Color(83, 65, 157));
                }

                public void mouseExited(MouseEvent e) {
                    button.setBackground(SIDEBAR_PURPLE);
                }
            });
        }

        button.addActionListener(e -> action.run());

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(7));
    }

    // MAIN CONTENT

    private JPanel createMainContent() {

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(22, 25, 22, 25));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(
            new LineBorder(new Color(235, 234, 243), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(
            headingPanel, BoxLayout.Y_AXIS
        ));
        headingPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(TEXT);

        JLabel welcome = new JLabel("Welcome back, " + adminName + "!");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcome.setForeground(MUTED);

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(welcome);

        JButton refresh = new JButton("Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refresh.setForeground(Color.WHITE);
        refresh.setBackground(PURPLE);
        refresh.setFocusPainted(false);
        refresh.setBorderPainted(false);
        refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refresh.setPreferredSize(new Dimension(110, 38));

        refresh.addActionListener(e -> refreshStatistics());

        header.add(headingPanel, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        // BODY

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);

        JLabel overview = new JLabel("LIBRARY OVERVIEW");
        overview.setFont(new Font("Segoe UI", Font.BOLD, 13));
        overview.setForeground(new Color(100, 100, 125));
        overview.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(overview);
        body.add(Box.createVerticalStrut(10));

        // STATISTICS CARDS - 2 X 2

        JPanel stats = new JPanel(new GridLayout(2, 2, 15, 15));
        stats.setBackground(BG);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        stats.setPreferredSize(new Dimension(900, 220));

        booksValue = new JLabel("0");
        availableValue = new JLabel("0");
        membersValue = new JLabel("0");
        issuedValue = new JLabel("0");

        stats.add(createStatCard(
            "BOOK TITLES", booksValue, "B",
            new Color(105, 76, 205)
        ));

        stats.add(createStatCard(
            "AVAILABLE COPIES", availableValue, "C",
            new Color(35, 165, 125)
        ));

        stats.add(createStatCard(
            "TOTAL MEMBERS", membersValue, "M",
            new Color(225, 145, 55)
        ));

        stats.add(createStatCard(
            "ACTIVE ISSUES", issuedValue, "I",
            new Color(220, 80, 105)
        ));

        body.add(stats);
        body.add(Box.createVerticalStrut(20));

        // QUICK ACTIONS

        JLabel quickHeading = new JLabel("QUICK ACTIONS");
        quickHeading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        quickHeading.setForeground(new Color(100, 100, 125));
        quickHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(quickHeading);
        body.add(Box.createVerticalStrut(10));

        JPanel lower = new JPanel(new GridLayout(1, 2, 15, 15));
        lower.setBackground(BG);
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        lower.add(createQuickActionsCard());
        lower.add(createReminderCard());

        body.add(lower);

        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);

        return content;
    }

    // STATISTICS CARD

    private JPanel createStatCard(
        String title,
        JLabel value,
        String symbol,
        Color accent
    ) {

        RoundedPanel card = new RoundedPanel(18, Color.WHITE);

        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(15, 18, 15, 18));

        JPanel iconPanel = new JPanel(new GridBagLayout());
        iconPanel.setPreferredSize(new Dimension(55, 55));
        iconPanel.setBackground(new Color(
            accent.getRed(),
            accent.getGreen(),
            accent.getBlue(),
            30
        ));

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 23));
        icon.setForeground(accent);

        iconPanel.add(icon);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(Color.WHITE);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heading.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 29));
        value.setForeground(accent);

        JLabel caption = new JLabel("Current records");
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        caption.setForeground(MUTED);

        details.add(heading);
        details.add(Box.createVerticalStrut(6));
        details.add(value);
        details.add(Box.createVerticalStrut(2));
        details.add(caption);

        card.add(iconPanel, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    // QUICK ACTIONS CARD

    private JPanel createQuickActionsCard() {

        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("Manage Your Library");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Choose an action to manage library records."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        top.add(title);
        top.add(Box.createVerticalStrut(5));
        top.add(subtitle);

        JPanel actions = new JPanel(new GridLayout(2, 2, 10, 10));
        actions.setBackground(Color.WHITE);

        actions.add(createActionButton(
            "Add / Manage Books",
            () -> new ManageBooksFrame().setVisible(true)
        ));

        actions.add(createActionButton(
            "Manage Members",
            () -> new ManageMembersFrame().setVisible(true)
        ));

        actions.add(createActionButton(
            "Issue Book",
            () -> new IssueReturnFrame(0).setVisible(true)
        ));

        actions.add(createActionButton(
            "Issue Records",
            () -> new IssueReturnFrame(2).setVisible(true)
        ));

        card.add(top, BorderLayout.NORTH);
        card.add(actions, BorderLayout.CENTER);

        return card;
    }

    // REMINDER CARD

    private JPanel createReminderCard() {

        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Library Reminder");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(PURPLE);

        JLabel message = new JLabel(
            "<html><div style='width:280px'>" +
            "Keep your library records accurate and updated." +
            "</div></html>"
        );
        message.setFont(new Font("Segoe UI", Font.BOLD, 13));
        message.setForeground(TEXT);

        JLabel details = new JLabel(
            "<html><div style='width:280px'>" +
            "Check active book issues regularly.<br>" +
            "Process returned books on time.<br>" +
            "Monitor available book copies.<br>" +
            "Refresh dashboard statistics after changes." +
            "</div></html>"
        );
        details.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        details.setForeground(MUTED);

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(message);
        card.add(Box.createVerticalStrut(12));
        card.add(details);

        return card;
    }

    // QUICK ACTION BUTTON

    private JButton createActionButton(
        String text,
        Runnable action
    ) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(DARK_PURPLE);
        button.setBackground(new Color(244, 241, 255));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(230, 224, 252));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(244, 241, 255));
            }
        });

        button.addActionListener(e -> action.run());

        return button;
    }

    // DATABASE STATISTICS

    private void refreshStatistics() {

        String sql =
            "SELECT " +
            "(SELECT COUNT(*) FROM books) AS total_books, " +
            "(SELECT COALESCE(SUM(available_copies),0) FROM books) AS available_books, " +
            "(SELECT COUNT(*) FROM members) AS total_members, " +
            "(SELECT COUNT(*) FROM book_issues WHERE status='ISSUED') AS active_issues";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    booksValue.setText(rs.getString("total_books"));
                    availableValue.setText(rs.getString("available_books"));
                    membersValue.setText(rs.getString("total_members"));
                    issuedValue.setText(rs.getString("active_issues"));
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load dashboard statistics:\n" +
                e.getMessage()
            );
        }
    }

    // ROUNDED PANEL

    private static class RoundedPanel extends JPanel {

        private int radius;
        private Color panelColor;

        public RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.panelColor = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(panelColor);

            g2.fillRoundRect(
                0, 0,
                getWidth(),
                getHeight(),
                radius, radius
            );

            g2.dispose();
        }
    }
}
