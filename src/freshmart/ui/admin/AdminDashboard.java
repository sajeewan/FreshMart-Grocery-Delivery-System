package freshmart.ui.admin;

import freshmart.model.User;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
import freshmart.ui.components.SidebarPanel;
import freshmart.ui.login.LoginFrame;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class AdminDashboard extends JFrame {

    private final User loggedInAdmin;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ProductManagementPanel productPanel;
    private final CustomerManagementPanel customerPanel;
    private final CategoryListPanel categoryPanel;
    private final OrderManagementPanel orderPanel;
    private final AdminNotificationPanel notificationPanel;

    public AdminDashboard(User loggedInAdmin) {
        this.loggedInAdmin = loggedInAdmin;
        this.productPanel = new ProductManagementPanel(this);
        this.customerPanel = new CustomerManagementPanel(this);
        this.categoryPanel = new CategoryListPanel();
        this.orderPanel = new OrderManagementPanel();
        this.notificationPanel = new AdminNotificationPanel();

        setTitle("FreshMart - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT));
        setLocationRelativeTo(null);
        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.add(new HeaderPanel("Admin Dashboard"), BorderLayout.NORTH);

        SidebarPanel sidebar = new SidebarPanel();
        sidebar.addMenuItem("Orders", unused -> {
            orderPanel.loadOrders();
            cardLayout.show(cardPanel, "ORDERS");
        });
        sidebar.addMenuItem("Notifications", unused -> {
            notificationPanel.loadNotifications();
            cardLayout.show(cardPanel, "NOTIFICATIONS");
        });
        sidebar.addMenuItem("Products", unused -> {
            productPanel.loadProducts();
            cardLayout.show(cardPanel, "PRODUCTS");
        });
        sidebar.addMenuItem("Categories", unused -> {
            categoryPanel.loadCategories();
            cardLayout.show(cardPanel, "CATEGORIES");
        });
        sidebar.addMenuItem("Customers", unused -> {
            customerPanel.loadCustomers();
            cardLayout.show(cardPanel, "CUSTOMERS");
        });
        mainPanel.add(sidebar, BorderLayout.WEST);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel heading = new JLabel("Welcome, " + loggedInAdmin.getFullName());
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

        cardPanel.setOpaque(false);
        cardPanel.add(productPanel, "PRODUCTS");
        cardPanel.add(categoryPanel, "CATEGORIES");
        cardPanel.add(customerPanel, "CUSTOMERS");
        cardPanel.add(orderPanel, "ORDERS");
        cardPanel.add(notificationPanel, "NOTIFICATIONS");
        contentPanel.add(cardPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        cardLayout.show(cardPanel, "ORDERS");
        orderPanel.loadOrders();
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}
