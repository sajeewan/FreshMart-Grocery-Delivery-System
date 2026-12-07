package freshmart.ui.login;

import freshmart.enums.UserRole;
import freshmart.model.User;
import freshmart.service.AuthService;
import freshmart.ui.admin.AdminDashboard;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
import freshmart.ui.customer.CustomerDashboard;
import freshmart.ui.register.RegisterFrame;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;


public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("FreshMart Grocery Delivery System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT));
        setLocationRelativeTo(null);
        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.add(new HeaderPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        centerPanel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIConstants.WHITE_COLOR);
        formPanel.setPreferredSize(new Dimension(420, 400));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(28, 40, 28, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Login to your FreshMart account");
        subtitleLabel.setFont(UIConstants.SUBTITLE_FONT);
        subtitleLabel.setForeground(UIConstants.TEXT_COLOR);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        formPanel.add(subtitleLabel, gbc);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(UIConstants.LABEL_FONT);
        emailLabel.setForeground(UIConstants.TEXT_COLOR);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(emailLabel, gbc);

        emailField = new JTextField();
        emailField.setFont(UIConstants.INPUT_FONT);
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        formPanel.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(UIConstants.LABEL_FONT);
        passwordLabel.setForeground(UIConstants.TEXT_COLOR);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField();
        passwordField.setFont(UIConstants.INPUT_FONT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(UIConstants.BUTTON_FONT);
        loginButton.setBackground(UIConstants.PRIMARY_COLOR);
        loginButton.setForeground(UIConstants.WHITE_COLOR);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(new EmptyBorder(10, 16, 10, 16));
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(loginButton, gbc);

        JButton registerButton = new JButton("Create Customer Account");
        registerButton.setFont(UIConstants.SUBTITLE_FONT);
        registerButton.setBackground(UIConstants.WHITE_COLOR);
        registerButton.setForeground(UIConstants.PRIMARY_COLOR);
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));
        registerButton.addActionListener(e -> openRegister());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        formPanel.add(registerButton, gbc);

        centerPanel.add(formPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    private void openRegister() {
        RegisterFrame registerFrame = new RegisterFrame();
        registerFrame.setVisible(true);
        dispose();
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(email, password);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid email or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (user.getRole() == UserRole.ADMIN) {
                AdminDashboard dashboard = new AdminDashboard(user);
                dashboard.setVisible(true);
                dispose();
                return;
            }

            if (user.getRole() == UserRole.CUSTOMER) {
                CustomerDashboard dashboard = new CustomerDashboard(user);
                dashboard.setVisible(true);
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not login: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
