package freshmart.ui.customer;

import freshmart.model.BuyNowSelection;
import freshmart.model.User;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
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

public class CustomerDashboard extends JFrame {

    private static final String CARD_SHOP = "shop";
    private static final String CARD_CHECKOUT = "checkout";
    private static final String CARD_ORDERS = "orders";
    private static final String CARD_NOTIFICATIONS = "notifications";

    private final User loggedInCustomer;
    private final BuyNowSelection buyNowSelection = new BuyNowSelection();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JLabel headingLabel = new JLabel();

    private ProductBrowsePanel browsePanel;
    private CheckoutPanel checkoutPanel;
    private CustomerOrdersPanel ordersPanel;
    private CustomerNotificationPanel notificationPanel;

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

        headingLabel.setText("Welcome, " + loggedInCustomer.getFullName());
        headingLabel.setFont(UIConstants.HEADING_FONT);
        headingLabel.setForeground(UIConstants.TEXT_COLOR);
        titleRow.add(headingLabel, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        rightActions.add(navButton("Shop", this::showShop));
        rightActions.add(navButton("My Orders", this::showOrders));
        rightActions.add(navButton("Notifications", this::showNotifications));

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
        rightActions.add(logoutButton);

        titleRow.add(rightActions, BorderLayout.EAST);

        browsePanel = new ProductBrowsePanel(buyNowSelection, this::openCheckout);
        checkoutPanel = new CheckoutPanel(loggedInCustomer, buyNowSelection, this::showShop);
        ordersPanel = new CustomerOrdersPanel(loggedInCustomer);
        notificationPanel = new CustomerNotificationPanel(loggedInCustomer);

        cardPanel.setOpaque(false);
        cardPanel.add(browsePanel, CARD_SHOP);
        cardPanel.add(checkoutPanel, CARD_CHECKOUT);
        cardPanel.add(ordersPanel, CARD_ORDERS);
        cardPanel.add(notificationPanel, CARD_NOTIFICATIONS);

        contentPanel.add(titleRow, BorderLayout.NORTH);
        contentPanel.add(cardPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
        showShop();
    }

    private JButton navButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.PRIMARY_COLOR);
        button.setForeground(UIConstants.WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void openCheckout(BuyNowSelection selection) {
        headingLabel.setText("Checkout");
        checkoutPanel.refresh();
        cardLayout.show(cardPanel, CARD_CHECKOUT);
    }

    private void showShop() {
        headingLabel.setText("Welcome, " + loggedInCustomer.getFullName());
        cardLayout.show(cardPanel, CARD_SHOP);
        browsePanel.loadProducts();
    }

    private void showOrders() {
        headingLabel.setText("My Orders");
        ordersPanel.loadOrders();
        cardLayout.show(cardPanel, CARD_ORDERS);
    }

    private void showNotifications() {
        headingLabel.setText("Notifications");
        notificationPanel.loadNotifications();
        cardLayout.show(cardPanel, CARD_NOTIFICATIONS);
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}
