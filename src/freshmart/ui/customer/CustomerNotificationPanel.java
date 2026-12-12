package freshmart.ui.customer;

import freshmart.model.Notification;
import freshmart.model.User;
import freshmart.service.NotificationService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Shows unread notifications only. View opens the message and marks it read.
 */
public class CustomerNotificationPanel extends JPanel {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final User customer;
    private final NotificationService notificationService = new NotificationService();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<Notification> current = new ArrayList<>();

    public CustomerNotificationPanel(User customer) {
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
        refreshButton.addActionListener(e -> loadNotifications());

        JButton viewButton = outlineButton("View");
        viewButton.addActionListener(e -> viewSelected());

        buttons.add(refreshButton);
        buttons.add(viewButton);
        add(buttons, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Message", "When"}, 0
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
                    viewSelected();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadNotifications() {
        tableModel.setRowCount(0);
        current.clear();
        try {
            List<Notification> list = notificationService.getUnreadForUser(customer.getUserId());
            current.addAll(list);
            for (Notification n : list) {
                tableModel.addRow(new Object[]{
                    n.getMessage(),
                    n.getCreatedAt() == null ? "-" : n.getCreatedAt().format(WHEN)
                });
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Notifications", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= current.size()) {
            JOptionPane.showMessageDialog(this, "Select a notification first.");
            return;
        }

        Notification n = current.get(row);
        String when = n.getCreatedAt() == null ? "-" : n.getCreatedAt().format(WHEN);
        JOptionPane.showMessageDialog(
                this,
                "When: " + when + "\n\n" + n.getMessage(),
                "Notification",
                JOptionPane.INFORMATION_MESSAGE
        );

        try {
            notificationService.markRead(n.getNotificationId());
            loadNotifications();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Notifications", JOptionPane.ERROR_MESSAGE);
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
