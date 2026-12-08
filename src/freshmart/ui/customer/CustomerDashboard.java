package freshmart.ui.customer;

import freshmart.model.User;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
import freshmart.ui.login.LoginFrame;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;


public class CustomerDashboard extends JFrame {

    private final User loggedInCustomer;
    private final ProductBrowsePanel browsePanel = new ProductBrowsePanel();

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
        mainPanel.add(new HeaderPanel("Shop FreshMart"), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 12));
        contentPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(16, 20, 20, 20));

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
        contentPanel.add(browsePanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}
