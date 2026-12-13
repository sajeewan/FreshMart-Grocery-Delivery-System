package freshmart.ui.customer;

import freshmart.enums.PaymentMethod;
import freshmart.model.BuyNowSelection;
import freshmart.model.DeliveryOrder;
import freshmart.model.User;
import freshmart.patterns.builder.OrderBuilder;
import freshmart.patterns.decorator.BillCalculator;
import freshmart.service.OrderService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class CheckoutPanel extends JPanel {

    private static final String[] TIME_SLOTS = {
        "09:00 - 11:00",
        "11:00 - 13:00",
        "14:00 - 16:00",
        "16:00 - 18:00"
    };

    private static final DateTimeFormatter DATE_LABEL =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);

    private final User customer;
    private final BuyNowSelection selection;
    private final Runnable onBackToShop;
    private final OrderService orderService = new OrderService();
    private final BillCalculator billCalculator = new BillCalculator();

    private final JComboBox<DateOption> dateBox = new JComboBox<>();
    private final JComboBox<String> timeSlotBox = new JComboBox<>(TIME_SLOTS);
    private final JComboBox<PaymentMethod> paymentBox = new JComboBox<>(PaymentMethod.values());
    private final JLabel productSummaryLabel = new JLabel();
    private final JTextArea invoiceArea = new JTextArea();
    private final JButton payButton = primaryButton("Pay & Place Order");

    public CheckoutPanel(User customer, BuyNowSelection selection, Runnable onBackToShop) {
        this.customer = customer;
        this.selection = selection;
        this.onBackToShop = onBackToShop;

        setLayout(new BorderLayout(0, 14));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel("Checkout");
        title.setFont(UIConstants.HEADING_FONT);
        title.setForeground(UIConstants.PRIMARY_COLOR);
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        productSummaryLabel.setFont(UIConstants.INPUT_FONT);
        productSummaryLabel.setForeground(UIConstants.TEXT_COLOR);
        productSummaryLabel.setAlignmentX(LEFT_ALIGNMENT);
        center.add(productSummaryLabel);
        center.add(Box.createVerticalStrut(12));
        center.add(createDeliveryRow());
        center.add(Box.createVerticalStrut(12));
        center.add(createPaymentRow());
        center.add(Box.createVerticalStrut(12));

        JLabel invoiceTitle = label("Invoice / bill (review before paying)");
        invoiceTitle.setAlignmentX(LEFT_ALIGNMENT);
        center.add(invoiceTitle);
        center.add(Box.createVerticalStrut(6));

        invoiceArea.setEditable(false);
        invoiceArea.setFont(UIConstants.INPUT_FONT);
        invoiceArea.setRows(8);
        invoiceArea.setLineWrap(true);
        invoiceArea.setWrapStyleWord(true);
        invoiceArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane invoiceScroll = new JScrollPane(invoiceArea);
        invoiceScroll.setAlignmentX(LEFT_ALIGNMENT);
        invoiceScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        center.add(invoiceScroll);

        add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton backButton = outlineButton("Back to Shop");
        backButton.addActionListener(e -> {
            if (onBackToShop != null) {
                onBackToShop.run();
            }
        });

        payButton.addActionListener(e -> placeOrderAndPay());

        actions.add(backButton);
        actions.add(payButton);
        add(actions, BorderLayout.SOUTH);

        dateBox.addActionListener(e -> refreshInvoice());
        timeSlotBox.addActionListener(e -> refreshInvoice());

        refresh();
    }

    public void refresh() {
        loadDateOptions();
        timeSlotBox.setSelectedIndex(0);
        paymentBox.setSelectedIndex(0);
        payButton.setEnabled(false);

        if (!selection.hasSelection()) {
            productSummaryLabel.setText("No product selected. Buy something from Shop first.");
            invoiceArea.setText("");
            return;
        }

        productSummaryLabel.setText(
                "<html><b>" + selection.getProduct().getProductName() + "</b>"
                        + " &nbsp;·&nbsp; " + selection.getProduct().getCategoryName()
                        + " &nbsp;·&nbsp; Qty " + selection.getQuantity()
                        + " &nbsp;·&nbsp; LKR "
                        + String.format("%.2f", selection.getLineTotal())
                        + "</html>"
        );

        refreshInvoice();
    }

    private void refreshInvoice() {
        if (!selection.hasSelection()) {
            invoiceArea.setText("");
            payButton.setEnabled(false);
            return;
        }

        try {
            DeliveryOrder order = buildOrderDraft();
            BillCalculator.BillResult bill = billCalculator.calculate(order.getItems());

            invoiceArea.setText(
                    "Customer: " + order.getCustomerName() + "\n"
                            + "Delivery: " + order.getDeliveryDate().format(DATE_LABEL)
                            + " · " + order.getTimeSlot() + "\n"
                            + "Address: "
                            + (order.getCustomerAddress() == null || order.getCustomerAddress().isBlank()
                                    ? "-" : order.getCustomerAddress())
                            + "\n\n"
                            + bill.description
                            + "\n\nReview this invoice, then click Pay & Place Order."
            );
            payButton.setEnabled(true);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            invoiceArea.setText(ex.getMessage());
            payButton.setEnabled(false);
        }
    }

    private DeliveryOrder buildOrderDraft() {
        DateOption selected = (DateOption) dateBox.getSelectedItem();
        if (selected == null) {
            throw new IllegalArgumentException("Please select a delivery date.");
        }

        return new OrderBuilder()
                .setCustomer(customer)
                .setBuyNowSelection(selection)
                .setDeliveryDate(selected.date)
                .setTimeSlot((String) timeSlotBox.getSelectedItem())
                .build();
    }

    private JPanel createDeliveryRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        row.add(fieldCol("Delivery date", dateBox));
        row.add(fieldCol("Time window", timeSlotBox));
        return row;
    }

    private JPanel createPaymentRow() {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        row.add(label("Payment method (simulated)"), BorderLayout.NORTH);
        paymentBox.setFont(UIConstants.INPUT_FONT);
        row.add(paymentBox, BorderLayout.CENTER);
        return row;
    }

    private JPanel fieldCol(String title, JComboBox<?> combo) {
        JPanel col = new JPanel(new BorderLayout(0, 4));
        col.setOpaque(false);
        col.add(label(title), BorderLayout.NORTH);
        combo.setFont(UIConstants.INPUT_FONT);
        col.add(combo, BorderLayout.CENTER);
        return col;
    }

    private void loadDateOptions() {
        dateBox.removeAllItems();
        LocalDate today = LocalDate.now();
        for (int i = 1; i <= 14; i++) {
            LocalDate date = today.plusDays(i);
            String prefix = (i == 1) ? "Tomorrow — " : "";
            dateBox.addItem(new DateOption(date, prefix + date.format(DATE_LABEL)));
        }
        dateBox.setSelectedIndex(0);
    }

    private void placeOrderAndPay() {
        try {
            DateOption selected = (DateOption) dateBox.getSelectedItem();
            if (selected == null) {
                throw new IllegalArgumentException("Please select a delivery date.");
            }

            PaymentMethod method = (PaymentMethod) paymentBox.getSelectedItem();
            DeliveryOrder draft = buildOrderDraft();
            BillCalculator.BillResult bill = billCalculator.calculate(draft.getItems());

            if (method == PaymentMethod.CARD) {
                Window owner = SwingUtilities.getWindowAncestor(this);
                CardPaymentDialog cardDialog = new CardPaymentDialog(owner, bill.finalAmount);
                cardDialog.setVisible(true);
                if (!cardDialog.isPaid()) {
                    return;
                }
            }

            OrderService.PlaceOrderResult result = orderService.placeOrder(
                    customer,
                    selection,
                    selected.date,
                    (String) timeSlotBox.getSelectedItem(),
                    method
            );

            selection.clear();

            String payNote = method == PaymentMethod.CARD
                    ? "Paid by card (simulated)."
                    : "Cash on Delivery confirmed.";

            String invoiceNo = result.invoice != null
                    ? result.invoice.getInvoiceNumber()
                    : "-";

            JOptionPane.showMessageDialog(
                    this,
                    payNote + "\nOrder #" + result.order.getOrderId()
                            + "\nInvoice: " + invoiceNo
                            + "\nAmount: LKR " + String.format("%.2f", result.order.getFinalAmount()),
                    "Order placed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (onBackToShop != null) {
                onBackToShop.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Checkout",
                    JOptionPane.WARNING_MESSAGE
            );
            refreshInvoice();
        }
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);
        return label;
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
                new EmptyBorder(8, 16, 8, 16)
        ));
        return button;
    }

    private static final class DateOption {
        private final LocalDate date;
        private final String label;

        private DateOption(LocalDate date, String label) {
            this.date = date;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}