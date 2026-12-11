package freshmart.ui.customer;

import freshmart.model.BuyNowSelection;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;


public class CheckoutPanel extends JPanel {

    private final BuyNowSelection selection;
    private final Runnable onBackToShop;

    private final JLabel productLabel = new JLabel("-", SwingConstants.LEFT);
    private final JLabel categoryLabel = new JLabel("-", SwingConstants.LEFT);
    private final JLabel qtyLabel = new JLabel("-", SwingConstants.LEFT);
    private final JLabel priceLabel = new JLabel("-", SwingConstants.LEFT);
    private final JLabel totalLabel = new JLabel("-", SwingConstants.LEFT);
    private final JLabel hintLabel = new JLabel();

    public CheckoutPanel(BuyNowSelection selection, Runnable onBackToShop) {
        this.selection = selection;
        this.onBackToShop = onBackToShop;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel title = new JLabel("Checkout");
        title.setFont(UIConstants.HEADING_FONT);
        title.setForeground(UIConstants.PRIMARY_COLOR);
        add(title, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(0, 1, 0, 10));
        details.setOpaque(false);
        details.add(row("Product", productLabel));
        details.add(row("Category", categoryLabel));
        details.add(row("Quantity", qtyLabel));
        details.add(row("Unit price", priceLabel));
        details.add(row("Line total", totalLabel));

        hintLabel.setFont(UIConstants.SUBTITLE_FONT);
        hintLabel.setForeground(UIConstants.TEXT_COLOR);
        details.add(hintLabel);

        add(details, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton backButton = new JButton("Back to Shop");
        backButton.setFont(UIConstants.BUTTON_FONT);
        backButton.setBackground(UIConstants.WHITE_COLOR);
        backButton.setForeground(UIConstants.PRIMARY_COLOR);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));
        backButton.addActionListener(e -> {
            if (this.onBackToShop != null) {
                this.onBackToShop.run();
            }
        });
        actions.add(backButton);
        add(actions, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        if (!selection.hasSelection()) {
            productLabel.setText("No product selected");
            categoryLabel.setText("-");
            qtyLabel.setText("-");
            priceLabel.setText("-");
            totalLabel.setText("-");
            hintLabel.setText("Choose a product from Shop and click Buy.");
            return;
        }

        productLabel.setText(selection.getProduct().getProductName());
        categoryLabel.setText(selection.getProduct().getCategoryName());
        qtyLabel.setText(String.valueOf(selection.getQuantity()));
        priceLabel.setText("LKR " + String.format("%.2f", selection.getProduct().getUnitPrice()));
        totalLabel.setText("LKR " + String.format("%.2f", selection.getLineTotal()));
        hintLabel.setText(
                "Next step: add delivery date/time, Builder validation, bill, payment, and invoice."
        );
    }

    private JPanel row(String title, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel key = new JLabel(title);
        key.setFont(UIConstants.LABEL_FONT);
        key.setForeground(UIConstants.TEXT_COLOR);

        valueLabel.setFont(UIConstants.INPUT_FONT);
        valueLabel.setForeground(UIConstants.PRIMARY_COLOR);

        panel.add(key, BorderLayout.WEST);
        panel.add(valueLabel, BorderLayout.EAST);
        return panel;
    }
}
