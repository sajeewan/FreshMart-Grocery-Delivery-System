package freshmart.ui.admin;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;
import freshmart.model.Invoice;
import freshmart.model.OrderItem;
import freshmart.service.OrderService;
import freshmart.ui.common.InvoiceViewDialog;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;


public class OrderManagementPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<DeliveryOrder> currentOrders = new ArrayList<>();
    private final JComboBox<OrderStatus> statusBox = new JComboBox<>();

    public OrderManagementPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(createActionRow(), BorderLayout.NORTH);
        top.add(createStatusRow(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Customer", "Delivery Date", "Time Slot", "Status", "Payment", "Final (LKR)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(UIConstants.INPUT_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UIConstants.LABEL_FONT);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshStatusOptions();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openItemsPopup();
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private JPanel createActionRow() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);

        JButton refreshButton = primaryButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        JButton itemsButton = outlineButton("View Items");
        itemsButton.addActionListener(e -> openItemsPopup());

        JButton invoiceButton = outlineButton("View Invoice");
        invoiceButton.addActionListener(e -> openInvoice());

        buttons.add(refreshButton);
        buttons.add(itemsButton);
        buttons.add(invoiceButton);
        return buttons;
    }

    private JPanel createStatusRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);

        JLabel label = new JLabel("Set status:");
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);

        statusBox.setFont(UIConstants.INPUT_FONT);
        statusBox.setPreferredSize(new Dimension(200, 34));
        statusBox.setEnabled(false);

        JButton updateButton = primaryButton("Update Status");
        updateButton.addActionListener(e -> updateStatus());

        row.add(label);
        row.add(statusBox);
        row.add(updateButton);
        return row;
    }

    public void loadOrders() {
        tableModel.setRowCount(0);
        currentOrders.clear();
        statusBox.removeAllItems();
        statusBox.setEnabled(false);

        try {
            List<DeliveryOrder> orders = orderService.getAllOrders();
            currentOrders.addAll(orders);

            for (DeliveryOrder order : orders) {
                tableModel.addRow(new Object[]{
                    order.getCustomerName(),
                    order.getDeliveryDate(),
                    order.getTimeSlot(),
                    order.getStatus().getDisplayName(),
                    order.getPaymentStatus().getDisplayName(),
                    String.format("%.2f", order.getFinalAmount())
                });
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Orders", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshStatusOptions() {
        statusBox.removeAllItems();

        int row = table.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            statusBox.setEnabled(false);
            return;
        }

        DeliveryOrder order = currentOrders.get(row);
        List<OrderStatus> allowed = orderService.getAllowedNextStatuses(order.getStatus());
        for (OrderStatus status : allowed) {
            statusBox.addItem(status);
        }
        statusBox.setEnabled(!allowed.isEmpty());
    }

    private DeliveryOrder selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return null;
        }
        return currentOrders.get(row);
    }

    private void openItemsPopup() {
        DeliveryOrder order = selectedOrder();
        if (order == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);

        DefaultTableModel itemsModel = new DefaultTableModel(
                new String[]{"Product", "Category", "Qty", "Unit Price (LKR)", "Line Total (LKR)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        for (OrderItem item : order.getItems()) {
            itemsModel.addRow(new Object[]{
                item.getProductName(),
                item.getCategoryName(),
                item.getQuantity(),
                String.format("%.2f", item.getUnitPrice()),
                String.format("%.2f", item.getLineTotal())
            });
        }

        JTable itemsTable = new JTable(itemsModel);
        itemsTable.setFont(UIConstants.INPUT_FONT);
        itemsTable.setRowHeight(28);
        itemsTable.getTableHeader().setFont(UIConstants.LABEL_FONT);

        JDialog dialog = new JDialog(owner, "Order items", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 360);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UIConstants.WHITE_COLOR);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        JButton closeButton = outlineButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        actions.add(closeButton);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(520, 280));
        dialog.setVisible(true);
    }

    private void openInvoice() {
        DeliveryOrder order = selectedOrder();
        if (order == null) {
            return;
        }
        try {
            Invoice invoice = orderService.getInvoiceForOrder(order.getOrderId());
            if (invoice == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "No invoice found for this order.\n(Older orders placed before invoice was added.)",
                        "Invoice",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }
            Window owner = SwingUtilities.getWindowAncestor(this);
            new InvoiceViewDialog(owner, invoice).setVisible(true);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invoice", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus() {
        DeliveryOrder order = selectedOrder();
        if (order == null) {
            return;
        }

        OrderStatus selected = (OrderStatus) statusBox.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No status available for this order.");
            return;
        }

        if (selected == OrderStatus.CANCELLED) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Cancel this order for " + order.getCustomerName() + "?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            orderService.updateOrderStatus(order.getOrderId(), selected);
            JOptionPane.showMessageDialog(
                    this,
                    "Status updated to " + selected.getDisplayName() + ".\nCustomer was notified.",
                    "Orders",
                    JOptionPane.INFORMATION_MESSAGE
            );
            loadOrders();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Orders", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.PRIMARY_COLOR);
        button.setForeground(UIConstants.WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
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
                new EmptyBorder(7, 13, 7, 13)
        ));
        return button;
    }
}
