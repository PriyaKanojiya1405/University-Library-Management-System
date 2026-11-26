
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MemberDashboard extends JFrame {

    private final int memberId;
    private final String memberName;

    private final Color purple = new Color(65, 43, 145);
    private final Color darkPurple = new Color(48, 31, 112);
    private final Color background = new Color(246, 245, 251);
    private final Color textColor = new Color(55, 55, 70);
    private final Color borderColor = new Color(229, 225, 240);

    private JPanel mainContent;

    public MemberDashboard(int memberId, String memberName) {

        this.memberId = memberId;
        this.memberName = memberName;

        setTitle("University Library - Member Dashboard");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(background);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(purple);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 18, 25, 18));

        JLabel logo = new JLabel("LIBRARY");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);

        JLabel logoSubtitle = new JLabel("MEMBER PORTAL");
        logoSubtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        logoSubtitle.setForeground(new Color(215, 205, 245));
        logoSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(logoSubtitle);
        sidebar.add(Box.createVerticalStrut(45));

        addMenu(sidebar, "Dashboard", this::showDashboard);

        addMenu(sidebar, "Search Books", () ->
            new MemberSearchBooksFrame(memberId).setVisible(true));

        addMenu(sidebar, "My Issued Books", () ->
            new MyBooksFrame(memberId).setVisible(true));

        addMenu(sidebar, "My Profile", () ->
            new MemberProfileFrame(memberId).setVisible(true));

        sidebar.add(Box.createVerticalGlue());

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(130, 110, 190));
        separator.setMaximumSize(new Dimension(200, 1));

        sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(18));

        JLabel accountLabel = new JLabel("LOGGED IN AS");
        accountLabel.setFont(new Font("Arial", Font.BOLD, 10));
        accountLabel.setForeground(new Color(210, 200, 240));
        accountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(accountLabel);
        sidebar.add(Box.createVerticalStrut(8));

        JLabel name = new JLabel(memberName);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Arial", Font.BOLD, 15));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(name);
        sidebar.add(Box.createVerticalStrut(18));

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(200, 42));
        logout.setPreferredSize(new Dimension(200, 42));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setBackground(new Color(220, 70, 90));
        logout.setForeground(Color.WHITE);
        logout.setFont(new Font("Arial", Font.BOLD, 14));
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(logout);

        // MAIN CONTENT AREA
        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(background);

        main.add(sidebar, BorderLayout.WEST);
        main.add(mainContent, BorderLayout.CENTER);

        add(main);

        showDashboard();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void addMenu(JPanel panel, String text, Runnable action) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(200, 45));
        button.setPreferredSize(new Dimension(200, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBackground(purple);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> action.run());

        panel.add(button);
        panel.add(Box.createVerticalStrut(9));
    }

    private void showDashboard() {

        mainContent.removeAll();

        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(background);
        panel.setBorder(new EmptyBorder(35, 40, 35, 40));

        // HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(background);

        JLabel heading = new JLabel("Welcome, " + memberName);
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(purple);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Welcome to your University Library member account"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(new Color(110, 110, 125));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(heading);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitle);

        // SECTION TITLE
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(background);

        JLabel sectionTitle = new JLabel("Your Library");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 21));
        sectionTitle.setForeground(textColor);

        JLabel sectionSubtitle = new JLabel(
            "Access your books and library services"
        );
        sectionSubtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        sectionSubtitle.setForeground(new Color(120, 120, 135));

        JPanel sectionLabels = new JPanel();
        sectionLabels.setLayout(new BoxLayout(sectionLabels, BoxLayout.Y_AXIS));
        sectionLabels.setBackground(background);
        sectionLabels.add(sectionTitle);
        sectionLabels.add(Box.createVerticalStrut(5));
        sectionLabels.add(sectionSubtitle);

        section.add(sectionLabels, BorderLayout.WEST);

        // DASHBOARD CARDS
        JPanel cards = new JPanel(new GridLayout(1, 2, 22, 22));
        cards.setBackground(background);

        cards.add(createCard(
            "My Issued Books",
            "View your issued books, issue dates and due dates.",
            "View Books",
            () -> new MyBooksFrame(memberId).setVisible(true)
        ));

        cards.add(createCard(
            "Search Books",
            "Explore the library collection and find available books.",
            "Search Now",
            () -> new MemberSearchBooksFrame(memberId).setVisible(true)
        ));

        // PROFILE CARD
        JPanel profileCard = createCard(
            "My Profile",
            "View your personal information and library account details.",
            "View Profile",
            () -> new MemberProfileFrame(memberId).setVisible(true)
        );

        JPanel cardArea = new JPanel(new BorderLayout(0, 22));
        cardArea.setBackground(background);
        cardArea.add(section, BorderLayout.NORTH);
        cardArea.add(cards, BorderLayout.CENTER);

        JPanel lowerArea = new JPanel(new BorderLayout());
        lowerArea.setBackground(background);
        lowerArea.add(profileCard, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 25));
        center.setBackground(background);
        center.add(header, BorderLayout.NORTH);
        center.add(cardArea, BorderLayout.CENTER);
        center.add(lowerArea, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.NORTH);

        mainContent.add(panel, BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    private JPanel createCard(
        String title,
        String description,
        String buttonText,
        Runnable action
    ) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(purple);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detail = new JLabel(
            "<html><div style='width:250px'>" +
            description +
            "</div></html>"
        );
        detail.setFont(new Font("Arial", Font.PLAIN, 14));
        detail.setForeground(new Color(105, 105, 120));
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton button = new JButton(buttonText);
        button.setBackground(purple);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(125, 38));
        button.setMaximumSize(new Dimension(145, 38));

        button.addActionListener(e -> action.run());

        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        card.add(detail);
        card.add(Box.createVerticalStrut(22));
        card.add(button);

        return card;
    }
}
