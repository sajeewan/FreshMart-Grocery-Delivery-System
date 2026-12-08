package freshmart.ui.admin;

import freshmart.model.User;
import freshmart.service.CustomerService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CustomerManagementPanel extends JPanel {

    private final JFrame parentFrame;
    private final CustomerService customerService = new CustomerService();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<User> currentCustomers = new ArrayList<>();
    private final JTextField searchField = new JTextField();

    public CustomerManagementPanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(0, 15));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setOpaque(false);
        topPanel.add(createFilterPanel(), BorderLayout.NORTH);
        topPanel.add(createButtonPanel(), BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
            "ID",
            "Full Name",
            "Email",
            "NIC",
            "Contact",
            "Delivery Address"
        };

        tableModel = new DefaultTableModel(columns, 0) {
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));
        add(scrollPane, BorderLayout.CENTER);

        loadCustomers();
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(UIConstants.LABEL_FONT);
        searchLabel.setForeground(UIConstants.TEXT_COLOR);

        searchField.setFont(UIConstants.INPUT_FONT);
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.addActionListener(e -> loadCustomers());

        JButton searchButton = createPrimaryButton("Search");
        searchButton.addActionListener(e -> loadCustomers());

        JButton clearButton = createPrimaryButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
        });

        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(clearButton);
        return filterPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton addButton = createPrimaryButton("Add Customer");
        addButton.addActionListener(e -> addCustomer());

        JButton editButton = createPrimaryButton("Edit");
        editButton.addActionListener(e -> editCustomer());

        JButton deleteButton = createPrimaryButton("Delete");
        deleteButton.addActionListener(e -> deleteCustomer());

        JButton refreshButton = createPrimaryButton("Refresh");
        refreshButton.addActionListener(e -> loadCustomers());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        return buttonPanel;
    }

    public void loadCustomers() {
        tableModel.setRowCount(0);
        currentCustomers.clear();

        try {
            List<User> customers = customerService.searchCustomers(searchField.getText());
            for (User customer : customers) {
                currentCustomers.add(customer);
                tableModel.addRow(new Object[]{
                    customer.getUserId(),
                    customer.getFullName(),
                    customer.getEmail(),
                    customer.getNic(),
                    customer.getContactNumber(),
                    customer.getDeliveryAddress()
                });
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private User getSelectedCustomer() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a customer first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return currentCustomers.get(selectedRow);
    }

    private void addCustomer() {
        CustomerFormDialog dialog = new CustomerFormDialog(parentFrame, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadCustomers();
        }
    }

    private void editCustomer() {
        User selected = getSelectedCustomer();
        if (selected == null) {
            return;
        }

        CustomerFormDialog dialog = new CustomerFormDialog(parentFrame, selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadCustomers();
        }
    }

    private void deleteCustomer() {
        User selected = getSelectedCustomer();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete customer \"" + selected.getFullName() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            customerService.deleteCustomer(selected.getUserId());
            loadCustomers();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.PRIMARY_COLOR);
        button.setForeground(UIConstants.WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return button;
    }
}
