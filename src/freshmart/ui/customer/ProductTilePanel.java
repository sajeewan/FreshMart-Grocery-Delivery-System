package freshmart.ui.customer;

import freshmart.enums.StockStatus;
import freshmart.model.BuyNowSelection;
import freshmart.model.Product;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class ProductTilePanel extends JPanel {

    private final BuyNowSelection selection;
    private final Consumer<BuyNowSelection> onBuyNow;

    public ProductTilePanel(
            Product product,
            BuyNowSelection selection,
            Consumer<BuyNowSelection> onBuyNow
    ) {
        this.selection = selection;
        this.onBuyNow = onBuyNow;

        setLayout(new BorderLayout(0, 10));
        setBackground(UIConstants.WHITE_COLOR);
        setPreferredSize(new Dimension(220, 250));
        setMinimumSize(new Dimension(220, 250));
        setMaximumSize(new Dimension(220, 250));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel imagePlaceholder = new JPanel(new GridLayout(1, 1));
        imagePlaceholder.setPreferredSize(new Dimension(190, 90));
        imagePlaceholder.setBackground(new Color(232, 242, 234));
        imagePlaceholder.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));

        JLabel placeholderLabel = new JLabel(product.getCategoryName(), SwingConstants.CENTER);
        placeholderLabel.setFont(UIConstants.SUBTITLE_FONT);
        placeholderLabel.setForeground(UIConstants.PRIMARY_COLOR);
        imagePlaceholder.add(placeholderLabel);
        add(imagePlaceholder, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(0, 1, 0, 4));
        details.setOpaque(false);

        JLabel nameLabel = new JLabel("<html><b>" + product.getProductName() + "</b></html>");
        nameLabel.setFont(UIConstants.LABEL_FONT);
        nameLabel.setForeground(UIConstants.TEXT_COLOR);

        JLabel priceLabel = new JLabel("LKR " + String.format("%.2f", product.getUnitPrice()));
        priceLabel.setFont(UIConstants.HEADING_FONT);
        priceLabel.setForeground(UIConstants.PRIMARY_COLOR);

        JLabel statusLabel = new JLabel(product.getStockStatus().getDisplayName());
        statusLabel.setFont(UIConstants.SUBTITLE_FONT);
        statusLabel.setForeground(UIConstants.TEXT_COLOR);

        details.add(nameLabel);
        details.add(priceLabel);
        details.add(statusLabel);
        add(details, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionPanel.setOpaque(false);

        JButton buyButton = new JButton("Buy");
        buyButton.setFont(UIConstants.BUTTON_FONT);
        buyButton.setFocusPainted(false);
        buyButton.setBorder(new EmptyBorder(8, 28, 8, 28));

        boolean available = product.getStockStatus() != StockStatus.OUT_OF_STOCK;
        if (available) {
            buyButton.setBackground(UIConstants.PRIMARY_COLOR);
            buyButton.setForeground(UIConstants.WHITE_COLOR);
            buyButton.addActionListener(e -> onBuyClicked(product));
        } else {
            buyButton.setText("Out of Stock");
            buyButton.setEnabled(false);
            buyButton.setBackground(UIConstants.BORDER_COLOR);
            buyButton.setForeground(UIConstants.TEXT_COLOR);
        }

        actionPanel.add(buyButton);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void onBuyClicked(Product product) {
        String input = JOptionPane.showInputDialog(
                this,
                "Quantity for \"" + product.getProductName() + "\":",
                "1"
        );
        if (input == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(input.trim());
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.");
                return;
            }
            if (quantity > product.getStockQuantity()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Only " + product.getStockQuantity() + " units available."
                );
                return;
            }

            selection.set(product, quantity);
            if (onBuyNow != null) {
                onBuyNow.accept(selection);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid whole number.");
        }
    }
}
