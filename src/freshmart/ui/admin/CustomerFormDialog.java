package freshmart.ui.admin;

import freshmart.model.User;
import freshmart.service.CustomerService;
import freshmart.ui.common.UIConstants;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;


public class CustomerFormDialog extends JDialog {

    private final CustomerService customerService = new CustomerService();
    private final User existingCustomer;

    private final JTextField fullNameField = new JTextField();
    private final JTextField nicField = new JTextField();
    private final JTextField contactField = new JTextField();
    private final JTextArea addressArea = new JTextArea();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    private boolean saved = false;

    public CustomerFormDialog(JFrame parent, User existingCustomer) {
        super(parent, existingCustomer == null ? "Add Customer" : "Edit Customer", true);
        this.existingCustomer = existingCustomer;

        setSize(460, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        initializeUI();
        fillExistingValues();
    }

    public boolean isSaved() {
        return saved;
    }

    private void initializeUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIConstants.WHITE_COLOR);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        int y = 0;
        y = addLabeledField(panel, gbc, y, "Full Name", fullNameField);
        y = addLabeledField(panel, gbc, y, "NIC", nicField);
        y = addLabeledField(panel, gbc, y, "Contact Number", contactField);

        gbc.gridy = y++;
        panel.add(createLabel("Delivery Address"), gbc);

        addressArea.setFont(UIConstants.INPUT_FONT);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));
        addressScroll.setPreferredSize(new Dimension(100, 90));
        gbc.gridy = y++;
        panel.add(addressScroll, gbc);

        y = addLabeledField(panel, gbc, y, "Email Address", emailField);

        String passwordLabel = existingCustomer == null
                ? "Password"
                : "Password (leave blank to keep current)";
        y = addLabeledField(panel, gbc, y, passwordLabel, passwordField);

        JButton saveButton = new JButton(existingCustomer == null ? "Save Customer" : "Update Customer");
        saveButton.setFont(UIConstants.BUTTON_FONT);
        saveButton.setBackground(UIConstants.PRIMARY_COLOR);
        saveButton.setForeground(UIConstants.WHITE_COLOR);
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveCustomer());
        gbc.gridy = y;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(saveButton, gbc);

        setContentPane(panel);
    }

    private void fillExistingValues() {
        if (existingCustomer == null) {
            return;
        }

        fullNameField.setText(existingCustomer.getFullName());
        nicField.setText(existingCustomer.getNic());
        contactField.setText(existingCustomer.getContactNumber());
        addressArea.setText(existingCustomer.getDeliveryAddress());
        emailField.setText(existingCustomer.getEmail());
    }

    private void saveCustomer() {
        try {
            String password = new String(passwordField.getPassword());

            if (existingCustomer == null) {
                customerService.addCustomer(
                        fullNameField.getText(),
                        nicField.getText(),
                        contactField.getText(),
                        addressArea.getText(),
                        emailField.getText(),
                        password
                );
            } else {
                customerService.updateCustomer(
                        existingCustomer,
                        fullNameField.getText(),
                        nicField.getText(),
                        contactField.getText(),
                        addressArea.getText(),
                        emailField.getText(),
                        password
                );
            }

            saved = true;
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Save Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int addLabeledField(
            JPanel panel,
            GridBagConstraints gbc,
            int y,
            String labelText,
            JTextField field
    ) {
        gbc.gridy = y++;
        gbc.insets = new Insets(4, 0, 4, 0);
        panel.add(createLabel(labelText), gbc);

        styleField(field);
        gbc.gridy = y++;
        panel.add(field, gbc);
        return y;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(UIConstants.INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }
}
