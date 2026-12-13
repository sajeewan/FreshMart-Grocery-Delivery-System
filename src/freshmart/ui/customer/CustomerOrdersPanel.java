package freshmart.ui.customer;

import freshmart.enums.OrderStatus;
import freshmart.model.DeliveryOrder;
import freshmart.model.Invoice;
import freshmart.model.OrderItem;
import freshmart.model.User;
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
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;


public class CustomerOrdersPanel extends JPanel {

    private final User customer;
    private final OrderService orderService = new OrderService();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<DeliveryOrder> currentOrders = new ArrayList<>();

    public CustomerOrdersPanel(User customer) {
        this.customer = customer;

        setLayout(new BorderLayout(0, 15));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);

        JButton refreshButton = primaryButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        JButton viewButton = outlineButton("View Items");
        viewButton.addActionListener(e -> openItemsPopup());

        JButton invoiceButton = outlineButton("View Invoice");
        invoiceButton.addActionListener(e -> openInvoice());

        JButton cancelButton = outlineButton("Cancel Order");
        cancelButton.addActionListener(e -> cancelSelectedOrder());

        buttons.add(refreshButton);
        buttons.add(viewButton);
        buttons.add(invoiceButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Delivery Date", "Time Slot", "Status", "Payment", "Final (LKR)"},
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

    public void loadOrders() {
        tableModel.setRowCount(0);
        currentOrders.clear();

        try {
            List<DeliveryOrder> orders = orderService.getCustomerOrders(customer.getUserId());
            currentOrders.addAll(orders);
            for (DeliveryOrder order : orders) {
                tableModel.addRow(new Object[]{
                    order.getDeliveryDate(),
                    order.getTimeSlot(),
                    order.getStatus().getDisplayName(),
                    order.getPaymentStatus().getDisplayName(),
                    String.format("%.2f", order.getFinalAmount())
                });
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "My Orders", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DeliveryOrder selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return null;
        }
        return currentOrders.get(row);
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

    private void cancelSelectedOrder() {
        DeliveryOrder order = selectedOrder();
        if (order == null) {
            return;
        }
        if (order.getStatus() != OrderStatus.PLACED) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only orders with status Placed can be cancelled.\n"
                            + "Current status: " + order.getStatus().getDisplayName() + ".",
                    "Cancel Order",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel this order for " + order.getDeliveryDate()
                        + " (" + order.getTimeSlot() + ")?\nStock will be restored.",
                "Confirm cancel",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            orderService.cancelOrderByCustomer(order.getOrderId(), customer.getUserId());
            JOptionPane.showMessageDialog(
                    this,
                    "Order cancelled. Admin was notified.",
                    "Cancel Order",
                    JOptionPane.INFORMATION_MESSAGE
            );
            loadOrders();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cancel Order", JOptionPane.WARNING_MESSAGE);
        }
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
