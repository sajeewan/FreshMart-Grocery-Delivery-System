package freshmart.ui.customer;

import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;


public class CardPaymentDialog extends JDialog {

    private static final String FAIL_CARD = "4000000000000002";

    private final JTextField nameField = new JTextField();
    private final JTextField numberField = new JTextField();
    private final JTextField expiryField = new JTextField();
    private final JPasswordField cvvField = new JPasswordField();

    private boolean paid;

    public CardPaymentDialog(Window parent, double amount) {
        super(parent, "Card Payment (Simulated)", ModalityType.APPLICATION_MODAL);
        setSize(480, 540);
        setMinimumSize(new Dimension(480, 540));
        setLocationRelativeTo(parent);
        setResizable(false);
        initializeUI(amount);
    }

    public boolean isPaid() {
        return paid;
    }

    private void initializeUI(double amount) {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UIConstants.WHITE_COLOR);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Pay LKR " + String.format("%.2f", amount));
        title.setFont(UIConstants.HEADING_FONT);
        title.setForeground(UIConstants.PRIMARY_COLOR);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridy = 0;
        form.add(label("Cardholder name"), gbc);
        gbc.gridy = 1;
        styleField(nameField, 44);
        form.add(nameField, gbc);

        gbc.gridy = 2;
        form.add(label("Card number (16 digits)"), gbc);
        gbc.gridy = 3;
        styleField(numberField, 40);
        limitDigits(numberField, 16);
        numberField.setToolTipText("Numbers only. Fail demo: 4000000000000002");
        form.add(numberField, gbc);

        gbc.gridy = 4;
        form.add(label("Expiry (MMYY)"), gbc);
        gbc.gridy = 5;
        styleField(expiryField, 40);
        limitDigits(expiryField, 4);
        expiryField.setToolTipText("Numbers only, e.g. 1227");
        form.add(expiryField, gbc);

        gbc.gridy = 6;
        form.add(label("CVV"), gbc);
        gbc.gridy = 7;
        styleField(cvvField, 40);
        limitDigits(cvvField, 4);
        form.add(cvvField, gbc);

        JLabel hint = new JLabel(
                "<html><span style='color:#555'>Simulation only — card number, expiry and CVV accept digits only.<br>"
                        + "Fail demo: 4000000000000002</span></html>"
        );
        hint.setFont(UIConstants.SUBTITLE_FONT);
        gbc.gridy = 8;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(hint, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton cancelButton = outlineButton("Cancel");
        cancelButton.addActionListener(e -> {
            paid = false;
            dispose();
        });

        JButton payButton = primaryButton("Pay Now");
        payButton.addActionListener(e -> processPayment());

        actions.add(cancelButton);
        actions.add(payButton);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void processPayment() {
        try {
            String name = nameField.getText().trim();
            String number = numberField.getText().trim();
            String expiry = expiryField.getText().trim();
            String cvv = new String(cvvField.getPassword()).trim();

            if (name.length() < 2) {
                throw new IllegalArgumentException("Enter the cardholder name.");
            }
            if (number.length() != 16) {
                throw new IllegalArgumentException("Card number must be 16 digits.");
            }
            if (expiry.length() != 4) {
                throw new IllegalArgumentException("Expiry must be 4 digits (MMYY).");
            }
            int month = Integer.parseInt(expiry.substring(0, 2));
            if (month < 1 || month > 12) {
                throw new IllegalArgumentException("Expiry month must be 01–12.");
            }
            if (cvv.length() < 3) {
                throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
            }

            if (FAIL_CARD.equals(number)) {
                throw new IllegalStateException("Payment declined by bank (simulated).");
            }

            paid = true;
            JOptionPane.showMessageDialog(
                    this,
                    "Card payment approved (simulated).\n"
                            + "Card ending " + number.substring(12),
                    "Payment",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Card Payment",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void limitDigits(JTextField field, int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                String filtered = digitsOnly(text);
                if (filtered.isEmpty()) {
                    return;
                }
                if (fb.getDocument().getLength() + filtered.length() > maxLength) {
                    return;
                }
                super.insertString(fb, offset, filtered, attrs);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String filtered = digitsOnly(text);
                int newLength = fb.getDocument().getLength() - length + filtered.length();
                if (newLength > maxLength) {
                    return;
                }
                super.replace(fb, offset, length, filtered, attrs);
            }

            private String digitsOnly(String text) {
                if (text == null) {
                    return "";
                }
                return text.replaceAll("\\D", "");
            }
        });
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);
        return label;
    }

    private void styleField(JTextField field, int height) {
        field.setFont(UIConstants.INPUT_FONT);
        field.setPreferredSize(new Dimension(400, height));
        field.setMinimumSize(new Dimension(400, height));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(10, 12, 10, 12)
        ));
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.PRIMARY_COLOR);
        button.setForeground(UIConstants.WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        return button;
    }

    private JButton outlineButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.WHITE_COLOR);
        button.setForeground(UIConstants.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(7, 15, 7, 15)
        ));
        return button;
    }
}
