package freshmart.ui.admin;

import freshmart.model.Category;
import freshmart.model.Product;
import freshmart.service.ProductService;
import freshmart.ui.common.UIConstants;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;


public class ProductFormDialog extends JDialog {

    private final ProductService productService = new ProductService();
    private final Product existingProduct;

    private final JTextField nameField = new JTextField();
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField priceField = new JTextField();
    private final JTextField quantityField = new JTextField();

    private boolean saved = false;

    public ProductFormDialog(JFrame parent, Product existingProduct) {
        super(parent, existingProduct == null ? "Add Product" : "Edit Product", true);
        this.existingProduct = existingProduct;

        setSize(420, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        initializeUI();
        loadCategories();
        fillExistingValues();
    }

    public boolean isSaved() {
        return saved;
    }

    private void initializeUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIConstants.WHITE_COLOR);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        gbc.gridy = 0;
        panel.add(createLabel("Product Name"), gbc);
        gbc.gridy = 1;
        styleField(nameField);
        panel.add(nameField, gbc);

        gbc.gridy = 2;
        panel.add(createLabel("Category"), gbc);
        gbc.gridy = 3;
        categoryBox.setFont(UIConstants.INPUT_FONT);
        panel.add(categoryBox, gbc);

        gbc.gridy = 4;
        panel.add(createLabel("Unit Price (LKR)"), gbc);
        gbc.gridy = 5;
        styleField(priceField);
        panel.add(priceField, gbc);

        gbc.gridy = 6;
        panel.add(createLabel("Stock Quantity"), gbc);
        gbc.gridy = 7;
        styleField(quantityField);
        panel.add(quantityField, gbc);

        JLabel hintLabel = new JLabel(
                "Status is set automatically: 0 Out, 1-10 Low, above 10 In Stock"
        );
        hintLabel.setFont(UIConstants.SUBTITLE_FONT);
        hintLabel.setForeground(UIConstants.TEXT_COLOR);
        gbc.gridy = 8;
        gbc.insets = new Insets(10, 0, 4, 0);
        panel.add(hintLabel, gbc);

        JButton saveButton = new JButton(existingProduct == null ? "Save Product" : "Update Product");
        saveButton.setFont(UIConstants.BUTTON_FONT);
        saveButton.setBackground(UIConstants.PRIMARY_COLOR);
        saveButton.setForeground(UIConstants.WHITE_COLOR);
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveProduct());
        gbc.gridy = 9;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(saveButton, gbc);

        setContentPane(panel);
    }

    private void loadCategories() {
        try {
            List<Category> categories = productService.getAllCategories();
            categoryBox.removeAllItems();
            for (Category category : categories) {
                categoryBox.addItem(category);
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

    private void fillExistingValues() {
        if (existingProduct == null) {
            quantityField.setText("0");
            return;
        }

        nameField.setText(existingProduct.getProductName());
        priceField.setText(String.valueOf(existingProduct.getUnitPrice()));
        quantityField.setText(String.valueOf(existingProduct.getStockQuantity()));

        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            Category category = categoryBox.getItemAt(i);
            if (category.getCategoryId() == existingProduct.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveProduct() {
        try {
            Category category = (Category) categoryBox.getSelectedItem();

            if (existingProduct == null) {
                productService.addProduct(
                        nameField.getText(),
                        category,
                        priceField.getText(),
                        quantityField.getText()
                );
            } else {
                productService.updateProduct(
                        existingProduct.getProductId(),
                        nameField.getText(),
                        category,
                        priceField.getText(),
                        quantityField.getText()
                );
            }

            saved = true;
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Save Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.LABEL_FONT);
        label.setForeground(UIConstants.TEXT_COLOR);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(UIConstants.INPUT_FONT);
        field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }
}
