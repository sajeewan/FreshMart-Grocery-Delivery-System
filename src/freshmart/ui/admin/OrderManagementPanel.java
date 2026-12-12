package freshmart.ui.admin;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;
import freshmart.model.OrderItem;
import freshmart.service.OrderService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class OrderManagementPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private final DefaultTableModel orderTableModel;
    private final DefaultTableModel itemTableModel;
    private final JTable orderTable;
    private final JTable itemTable;
    private final List<DeliveryOrder> currentOrders = new ArrayList<>();
    private final JComboBox<OrderStatus> statusBox = new JComboBox<>();
    private final JLabel itemsHeading = new JLabel("Order items");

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

        orderTableModel = new DefaultTableModel(
                new String[]{"Customer", "Delivery Date", "Time Slot", "Status", "Payment", "Final (LKR)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderTableModel);
        styleTable(orderTable);
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshStatusOptions();
                loadSelectedItems();
            }
        });

        itemTableModel = new DefaultTableModel(
                new String[]{"Product", "Category", "Qty", "Unit Price (LKR)", "Line Total (LKR)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(itemTableModel);
        styleTable(itemTable);

        itemsHeading.setFont(UIConstants.LABEL_FONT);
        itemsHeading.setForeground(UIConstants.TEXT_COLOR);
        itemsHeading.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setOpaque(false);
        itemsPanel.add(itemsHeading, BorderLayout.NORTH);
        itemsPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(orderTable),
                itemsPanel
        );
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private void styleTable(JTable table) {
        table.setFont(UIConstants.INPUT_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UIConstants.LABEL_FONT);
    }

    private JPanel createActionRow() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);

        JButton refreshButton = primaryButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        buttons.add(refreshButton);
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
        orderTableModel.setRowCount(0);
        itemTableModel.setRowCount(0);
        currentOrders.clear();
        statusBox.removeAllItems();
        statusBox.setEnabled(false);
        itemsHeading.setText("Order items");

        try {
            List<DeliveryOrder> orders = orderService.getAllOrders();
            currentOrders.addAll(orders);

            for (DeliveryOrder order : orders) {
                orderTableModel.addRow(new Object[]{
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

    private void loadSelectedItems() {
        itemTableModel.setRowCount(0);

        int row = orderTable.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            itemsHeading.setText("Order items");
            return;
        }

        DeliveryOrder order = currentOrders.get(row);
        itemsHeading.setText(
                "Items for " + order.getCustomerName()
                        + " · " + order.getDeliveryDate()
                        + " · " + order.getTimeSlot()
        );

        for (OrderItem item : order.getItems()) {
            itemTableModel.addRow(new Object[]{
                item.getProductName(),
                item.getCategoryName(),
                item.getQuantity(),
                String.format("%.2f", item.getUnitPrice()),
                String.format("%.2f", item.getLineTotal())
            });
        }
    }

    private void refreshStatusOptions() {
        statusBox.removeAllItems();

        int row = orderTable.getSelectedRow();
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
        int row = orderTable.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return null;
        }
        return currentOrders.get(row);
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
}
