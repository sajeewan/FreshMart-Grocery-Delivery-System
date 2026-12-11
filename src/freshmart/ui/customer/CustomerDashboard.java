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

    private final User loggedInCustomer;
    private final BuyNowSelection buyNowSelection = new BuyNowSelection();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JLabel headingLabel = new JLabel();

    private ProductBrowsePanel browsePanel;
    private CheckoutPanel checkoutPanel;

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

        browsePanel = new ProductBrowsePanel(buyNowSelection, this::openCheckout);
        checkoutPanel = new CheckoutPanel(loggedInCustomer, buyNowSelection, this::showShop);

        cardPanel.setOpaque(false);
        cardPanel.add(browsePanel, CARD_SHOP);
        cardPanel.add(checkoutPanel, CARD_CHECKOUT);

        contentPanel.add(titleRow, BorderLayout.NORTH);
        contentPanel.add(cardPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
        showShop();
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

    private void logout() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }
}
