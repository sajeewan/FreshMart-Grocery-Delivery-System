package freshmart.ui.customer;

import freshmart.model.User;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
import freshmart.ui.login.LoginFrame;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;


public class CustomerDashboard extends JFrame {

    private final User loggedInCustomer;

    public CustomerDashboard(User loggedInCustomer) {
        this.loggedInCustomer = loggedInCustomer;

        setTitle("FreshMart - Customer Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT));
        setLocationRelativeTo(null);
        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.add(new HeaderPanel("Customer Dashboard"), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel heading = new JLabel("Welcome, " + loggedInCustomer.getFullName());
        heading.setFont(UIConstants.HEADING_FONT);
        heading.setForeground(UIConstants.TEXT_COLOR);
        titleRow.add(heading, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(UIConstants.BUTTON_FONT);
        logoutButton.setBackground(UIConstants.WHITE_COLOR);
        logoutButton.setForeground(UIConstants.PRIMARY_COLOR);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));
        logoutButton.addActionListener(e -> logout());

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutButton);
        titleRow.add(logoutPanel, BorderLayout.EAST);

        contentPanel.add(titleRow, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        JPanel emptyCard = new JPanel(new BorderLayout(0, 10));
        emptyCard.setBackground(UIConstants.WHITE_COLOR);
        emptyCard.setPreferredSize(new Dimension(520, 220));
        emptyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(40, 40, 40, 40)
        ));

        JLabel titleLabel = new JLabel("Customer Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_COLOR);

        JLabel messageLabel = new JLabel(
                "<html><div style='text-align:center;'>"
                        + "This dashboard is empty for now.<br>"
                        + "Next step: browse products and place orders here."
                        + "</div></html>",
                SwingConstants.CENTER
        );
        messageLabel.setFont(UIConstants.SUBTITLE_FONT);
        messageLabel.setForeground(UIConstants.TEXT_COLOR);

        emptyCard.add(titleLabel, BorderLayout.NORTH);
        emptyCard.add(messageLabel, BorderLayout.CENTER);
        centerPanel.add(emptyCard);

        contentPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}
