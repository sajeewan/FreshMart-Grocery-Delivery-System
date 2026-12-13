package freshmart.ui.common;

import freshmart.model.DeliveryOrder;
import freshmart.model.Invoice;
import freshmart.model.OrderItem;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class InvoiceViewDialog extends JDialog {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public InvoiceViewDialog(Window parent, Invoice invoice) {
        super(parent, "Invoice", ModalityType.APPLICATION_MODAL);
        setSize(560, 520);
        setMinimumSize(new Dimension(480, 400));
        setLocationRelativeTo(parent);
        setResizable(true);
        initializeUI(invoice);
    }

    private void initializeUI(Invoice invoice) {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UIConstants.WHITE_COLOR);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JTextArea area = new JTextArea(formatInvoice(invoice));
        area.setEditable(false);
        area.setFont(UIConstants.INPUT_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        JButton closeButton = new JButton("Close");
        closeButton.setFont(UIConstants.BUTTON_FONT);
        closeButton.setBackground(UIConstants.WHITE_COLOR);
        closeButton.setForeground(UIConstants.PRIMARY_COLOR);
        closeButton.setFocusPainted(false);
        closeButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                new EmptyBorder(8, 16, 8, 16)
        ));
        closeButton.addActionListener(e -> dispose());
        actions.add(closeButton);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private String formatInvoice(Invoice invoice) {
        DeliveryOrder order = invoice.getOrder();
        StringBuilder sb = new StringBuilder();

        sb.append("INVOICE\n");
        sb.append("Invoice No: ").append(invoice.getInvoiceNumber()).append("\n");
        if (invoice.getGeneratedAt() != null) {
            sb.append("Generated: ").append(invoice.getGeneratedAt().format(WHEN)).append("\n");
        }
        sb.append("\n");

        if (order == null) {
            sb.append("Order details unavailable.");
            return sb.toString();
        }

        sb.append("Customer: ").append(nullSafe(order.getCustomerName())).append("\n");
        sb.append("Email: ").append(nullSafe(order.getCustomerEmail())).append("\n");
        sb.append("Address: ").append(nullSafe(order.getCustomerAddress())).append("\n");
        sb.append("Delivery: ").append(order.getDeliveryDate().format(DATE))
                .append(" · ").append(order.getTimeSlot()).append("\n");
        sb.append("Status: ").append(order.getStatus().getDisplayName()).append("\n");
        sb.append("Payment: ").append(order.getPaymentStatus().getDisplayName()).append("\n\n");

        sb.append("Items:\n");
        for (OrderItem item : order.getItems()) {
            sb.append("  ")
                    .append(item.getProductName())
                    .append(" (").append(item.getCategoryName()).append(")")
                    .append("  x").append(item.getQuantity())
                    .append(" @ LKR ").append(String.format("%.2f", item.getUnitPrice()))
                    .append(" = LKR ").append(String.format("%.2f", item.getLineTotal()))
                    .append("\n");
        }

        sb.append("\nProduct total: LKR ").append(String.format("%.2f", order.getProductTotal()));
        sb.append("\nDiscount: -LKR ").append(String.format("%.2f", order.getDiscountAmount()));
        sb.append("\nDelivery fee: LKR ").append(String.format("%.2f", order.getDeliveryFee()));
        sb.append("\nTax: LKR ").append(String.format("%.2f", order.getTaxAmount()));
        sb.append("\n------------------------------");
        sb.append("\nFinal amount: LKR ").append(String.format("%.2f", order.getFinalAmount()));
        return sb.toString();
    }

    private String nullSafe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
