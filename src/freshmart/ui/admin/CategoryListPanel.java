package freshmart.ui.admin;

import freshmart.model.Category;
import freshmart.service.CategoryService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;


public class CategoryListPanel extends JPanel {

    private final CategoryService categoryService = new CategoryService();
    private final DefaultTableModel tableModel;

    public CategoryListPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(UIConstants.WHITE_COLOR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel infoLabel = new JLabel(
                "Category pricing from FreshMart coursework rules (view only)."
        );
        infoLabel.setFont(UIConstants.SUBTITLE_FONT);
        infoLabel.setForeground(UIConstants.TEXT_COLOR);
        topPanel.add(infoLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(UIConstants.BUTTON_FONT);
        refreshButton.setBackground(UIConstants.PRIMARY_COLOR);
        refreshButton.setForeground(UIConstants.WHITE_COLOR);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        refreshButton.addActionListener(e -> loadCategories());
        buttonPanel.add(refreshButton);

        topPanel.add(buttonPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
            "ID",
            "Category",
            "Delivery Fee (LKR)",
            "Minimum Order (LKR)",
            "Discount %",
            "Tax %"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(UIConstants.INPUT_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UIConstants.LABEL_FONT);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));
        add(scrollPane, BorderLayout.CENTER);

        loadCategories();
    }

    public void loadCategories() {
        tableModel.setRowCount(0);

        try {
            List<Category> categories = categoryService.getAllCategories();
            for (Category category : categories) {
                tableModel.addRow(new Object[]{
                    category.getCategoryId(),
                    category.getCategoryName(),
                    category.getDeliveryFee(),
                    category.getMinimumOrder(),
                    category.getDiscountRate(),
                    category.getTaxRate()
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
}
