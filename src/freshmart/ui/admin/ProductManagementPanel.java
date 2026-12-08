package freshmart.ui.admin;

import freshmart.model.Category;
import freshmart.model.Product;
import freshmart.service.ProductService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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


public class ProductManagementPanel extends JPanel {

    private final JFrame parentFrame;
    private final ProductService productService = new ProductService();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<Product> currentProducts = new ArrayList<>();

    private final JTextField searchField = new JTextField();
    private final JComboBox<Category> categoryFilterBox = new JComboBox<>();

    public ProductManagementPanel(JFrame parentFrame) {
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
            "Product ID",
            "Name",
            "Category",
            "Unit Price",
            "Quantity",
            "Stock Status"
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

        loadCategoryFilter();
        loadProducts();
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(UIConstants.LABEL_FONT);
        searchLabel.setForeground(UIConstants.TEXT_COLOR);

        searchField.setFont(UIConstants.INPUT_FONT);
        searchField.setPreferredSize(new Dimension(180, 34));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.addActionListener(e -> loadProducts());

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(UIConstants.LABEL_FONT);
        categoryLabel.setForeground(UIConstants.TEXT_COLOR);

        categoryFilterBox.setFont(UIConstants.INPUT_FONT);
        categoryFilterBox.setPreferredSize(new Dimension(180, 34));

        JButton searchButton = createPrimaryButton("Search");
        searchButton.addActionListener(e -> loadProducts());

        JButton clearButton = createPrimaryButton("Clear");
        clearButton.addActionListener(e -> clearFilters());

        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(categoryLabel);
        filterPanel.add(categoryFilterBox);
        filterPanel.add(searchButton);
        filterPanel.add(clearButton);
        return filterPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton addButton = createPrimaryButton("Add Product");
        addButton.addActionListener(e -> addProduct());

        JButton editButton = createPrimaryButton("Edit");
        editButton.addActionListener(e -> editProduct());

        JButton deleteButton = createPrimaryButton("Delete");
        deleteButton.addActionListener(e -> deleteProduct());

        JButton refreshButton = createPrimaryButton("Refresh");
        refreshButton.addActionListener(e -> loadProducts());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        return buttonPanel;
    }

    private void loadCategoryFilter() {
        try {
            categoryFilterBox.removeAllItems();

            Category allCategories = new Category();
            allCategories.setCategoryId(0);
            allCategories.setCategoryName("All Categories");
            categoryFilterBox.addItem(allCategories);

            for (Category category : productService.getAllCategories()) {
                categoryFilterBox.addItem(category);
            }

            // Add after items are loaded so filling the combo does not trigger search.
            categoryFilterBox.addActionListener(e -> loadProducts());
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void loadProducts() {
        tableModel.setRowCount(0);
        currentProducts.clear();

        try {
            String searchText = searchField.getText();
            Category selectedCategory = (Category) categoryFilterBox.getSelectedItem();
            Integer categoryId = null;

            if (selectedCategory != null && selectedCategory.getCategoryId() > 0) {
                categoryId = selectedCategory.getCategoryId();
            }

            List<Product> products = productService.searchProducts(searchText, categoryId);
            for (Product product : products) {
                currentProducts.add(product);
                tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategoryName(),
                    product.getUnitPrice(),
                    product.getStockQuantity(),
                    product.getStockStatus().getDisplayName()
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

    private void clearFilters() {
        searchField.setText("");
        if (categoryFilterBox.getItemCount() > 0) {
            categoryFilterBox.setSelectedIndex(0);
        }
        loadProducts();
    }

    private Product getSelectedProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return currentProducts.get(selectedRow);
    }

    private void addProduct() {
        ProductFormDialog dialog = new ProductFormDialog(parentFrame, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadProducts();
        }
    }

    private void editProduct() {
        Product selected = getSelectedProduct();
        if (selected == null) {
            return;
        }

        ProductFormDialog dialog = new ProductFormDialog(parentFrame, selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadProducts();
        }
    }

    private void deleteProduct() {
        Product selected = getSelectedProduct();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete product \"" + selected.getProductName() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            productService.deleteProduct(selected.getProductId());
            loadProducts();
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
