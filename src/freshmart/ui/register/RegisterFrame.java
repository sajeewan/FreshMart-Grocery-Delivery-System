package freshmart.ui.register;

import freshmart.service.AuthService;
import freshmart.ui.common.UIConstants;
import freshmart.ui.components.HeaderPanel;
import freshmart.ui.login.LoginFrame;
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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;


public class RegisterFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField fullNameField;
    private JTextField nicField;
    private JTextField contactField;
    private JTextArea addressArea;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterFrame() {
        setTitle("FreshMart - Customer Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(UIConstants.WINDOW_WIDTH, 650));
        setLocationRelativeTo(null);
        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.add(new HeaderPanel("Create Customer Account"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        centerPanel.setBorder(new EmptyBorder(20, 20, 30, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIConstants.WHITE_COLOR);
        formPanel.setPreferredSize(new Dimension(560, 780));
        formPanel.setMinimumSize(new Dimension(560, 780));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(28, 44, 28, 44)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Create Your Account");
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Register to order groceries from FreshMart");
        subtitleLabel.setFont(UIConstants.SUBTITLE_FONT);
        subtitleLabel.setForeground(UIConstants.TEXT_COLOR);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        formPanel.add(subtitleLabel, gbc);

        fullNameField = addTextField(formPanel, gbc, 2, "Full Name");
        nicField = addTextField(formPanel, gbc, 4, "NIC");
        contactField = addTextField(formPanel, gbc, 6, "Contact Number");

        addLabel(formPanel, gbc, 8, "Delivery Address");
        addressArea = new JTextArea();
        addressArea.setFont(UIConstants.INPUT_FONT);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));
        Dimension addressSize = new Dimension(470, 150);
        addressScroll.setPreferredSize(addressSize);
        addressScroll.setMinimumSize(addressSize);
        addressScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        gbc.gridy = 9;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 12, 0);
        formPanel.add(addressScroll, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        emailField = addTextField(formPanel, gbc, 10, "Email Address");
        passwordField = addPasswordField(formPanel, gbc, 12, "Password");
        confirmPasswordField = addPasswordField(formPanel, gbc, 14, "Confirm Password");

        JButton registerButton = new JButton("Create Account");
        registerButton.setFont(UIConstants.BUTTON_FONT);
        registerButton.setBackground(UIConstants.PRIMARY_COLOR);
        registerButton.setForeground(UIConstants.WHITE_COLOR);
        registerButton.setFocusPainted(false);
        registerButton.setBorder(new EmptyBorder(10, 16, 10, 16));
        registerButton.addActionListener(e -> handleRegister());
        gbc.gridy = 16;
        gbc.insets = new Insets(8, 0, 8, 0);
        formPanel.add(registerButton, gbc);

        JButton backButton = new JButton("Back to Login");
        backButton.setFont(UIConstants.SUBTITLE_FONT);
        backButton.setBackground(UIConstants.WHITE_COLOR);
        backButton.setForeground(UIConstants.PRIMARY_COLOR);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));
        backButton.addActionListener(e -> goToLogin());
        gbc.gridy = 17;
        gbc.insets = new Insets(0, 0, 0, 0);
        formPanel.add(backButton, gbc);

        centerPanel.add(formPanel);

        JScrollPane pageScroll = new JScrollPane(centerPanel);
        pageScroll.setBorder(null);
        pageScroll.getViewport().setBackground(UIConstants.BACKGROUND_COLOR);
        pageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pageScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(pageScroll, BorderLayout.CENTER);
        setContentPane(mainPanel);
        getRootPane().setDefaultButton(registerButton);
    }

    private void handleRegister() {
        try {
            String error = authService.registerCustomer(
                    fullNameField.getText(),
                    nicField.getText(),
                    contactField.getText(),
                    addressArea.getText(),
                    emailField.getText(),
                    new String(passwordField.getPassword()),
                    new String(confirmPasswordField.getPassword())
            );

            if (error != null) {
                JOptionPane.showMessageDialog(
                        this,
                        error,
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully. Please login.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
            goToLogin();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not register: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void goToLogin() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }

    private JTextField addTextField(JPanel formPanel, GridBagConstraints gbc, int labelRow, String label) {
        addLabel(formPanel, gbc, labelRow, label);

        JTextField field = new JTextField();
        field.setFont(UIConstants.INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = labelRow + 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        formPanel.add(field, gbc);
        return field;
    }

    private JPasswordField addPasswordField(JPanel formPanel, GridBagConstraints gbc, int labelRow, String label) {
        addLabel(formPanel, gbc, labelRow, label);

        JPasswordField field = new JPasswordField();
        field.setFont(UIConstants.INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridy = labelRow + 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        formPanel.add(field, gbc);
        return field;
    }

    private void addLabel(JPanel formPanel, GridBagConstraints gbc, int row, String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 4, 0);
        formPanel.add(label, gbc);
    }
}
