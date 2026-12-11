package freshmart.ui.customer;

import freshmart.model.BuyNowSelection;
import freshmart.model.Category;
import freshmart.model.Product;
import freshmart.patterns.strategy.PricingStrategy;
import freshmart.patterns.strategy.PricingStrategyFactory;
import freshmart.service.ProductService;
import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;


public class ProductBrowsePanel extends JPanel {

    private final ProductService productService = new ProductService();
    private final BuyNowSelection selection;
    private final Consumer<BuyNowSelection> onBuyNow;

    private final JTextField searchField = new JTextField();
    private final JPanel categoryButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JPanel gridPanel = new JPanel();
    private final JLabel strategyInfoLabel = new JLabel(" ");

    private final Map<Integer, JButton> categoryButtons = new LinkedHashMap<>();
    private final Map<Integer, PricingStrategy> categoryStrategies = new LinkedHashMap<>();

    private Integer selectedCategoryId = null;

    public ProductBrowsePanel(BuyNowSelection selection, Consumer<BuyNowSelection> onBuyNow) {
        this.selection = selection;
        this.onBuyNow = onBuyNow;

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        add(createTopBar(), BorderLayout.NORTH);

        gridPanel.setLayout(new GridLayout(0, 4, 16, 16));
        gridPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        gridPanel.setBorder(new EmptyBorder(8, 4, 8, 4));

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(UIConstants.BACKGROUND_COLOR);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UIConstants.BACKGROUND_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadCategoryFilters();
        loadProducts();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel();
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        searchField.setFont(UIConstants.INPUT_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
                new EmptyBorder(10, 12, 10, 12)
        ));
        searchField.addActionListener(e -> loadProducts());

        JButton searchButton = new JButton("Search");
        searchButton.setFont(UIConstants.BUTTON_FONT);
        searchButton.setBackground(UIConstants.PRIMARY_COLOR);
        searchButton.setForeground(UIConstants.WHITE_COLOR);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(new EmptyBorder(10, 18, 10, 18));
        searchButton.addActionListener(e -> loadProducts());

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        categoryButtonPanel.setOpaque(false);
        categoryButtonPanel.setAlignmentX(LEFT_ALIGNMENT);

        strategyInfoLabel.setFont(UIConstants.SUBTITLE_FONT);
        strategyInfoLabel.setForeground(UIConstants.TEXT_COLOR);
        strategyInfoLabel.setBorder(new EmptyBorder(0, 4, 4, 4));

        topBar.add(searchRow);
        topBar.add(Box.createVerticalStrut(10));
        topBar.add(categoryButtonPanel);
        topBar.add(strategyInfoLabel);
        return topBar;
    }

    private void loadCategoryFilters() {
        categoryButtonPanel.removeAll();
        categoryButtons.clear();
        categoryStrategies.clear();

        try {
            JButton allButton = createFilterButton("All", null, null);
            categoryButtons.put(0, allButton);
            categoryButtonPanel.add(allButton);

            List<Category> categories = productService.getAllCategories();
            for (Category category : categories) {
                PricingStrategy strategy = PricingStrategyFactory.from(category);
                categoryStrategies.put(category.getCategoryId(), strategy);

                JButton button = createFilterButton(
                        category.getCategoryName(),
                        category.getCategoryId(),
                        strategy
                );
                categoryButtons.put(category.getCategoryId(), button);
                categoryButtonPanel.add(button);
            }

            highlightSelectedCategory();
            updateStrategyInfo();
            categoryButtonPanel.revalidate();
            categoryButtonPanel.repaint();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Category Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JButton createFilterButton(String text, Integer categoryId, PricingStrategy strategy) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.LABEL_FONT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));

        if (strategy != null) {
            button.setToolTipText(
                    "Delivery: LKR " + strategy.getDeliveryFee()
                            + " | Min order: LKR " + strategy.getMinimumOrder()
                            + " | Discount: " + strategy.getDiscountRate() + "%"
                            + " | Tax: " + strategy.getTaxRate() + "%"
            );
        }

        button.addActionListener(e -> {
            selectedCategoryId = categoryId;
            highlightSelectedCategory();
            updateStrategyInfo();
            loadProducts();
        });

        return button;
    }

    private void highlightSelectedCategory() {
        for (Map.Entry<Integer, JButton> entry : categoryButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean selected;

            if (selectedCategoryId == null) {
                selected = entry.getKey() == 0;
            } else {
                selected = entry.getKey().equals(selectedCategoryId);
            }

            if (selected) {
                button.setBackground(UIConstants.PRIMARY_COLOR);
                button.setForeground(UIConstants.WHITE_COLOR);
                button.setBorder(new EmptyBorder(8, 14, 8, 14));
            } else {
                button.setBackground(UIConstants.WHITE_COLOR);
                button.setForeground(UIConstants.PRIMARY_COLOR);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIConstants.PRIMARY_COLOR),
                        new EmptyBorder(7, 13, 7, 13)
                ));
            }
        }
    }

    private void updateStrategyInfo() {
        if (selectedCategoryId == null) {
            strategyInfoLabel.setText("Showing all categories. Select a category to see its pricing strategy.");
            return;
        }

        PricingStrategy strategy = categoryStrategies.get(selectedCategoryId);
        if (strategy == null) {
            strategyInfoLabel.setText(" ");
            return;
        }

        strategyInfoLabel.setText(
                "Strategy: " + strategy.getClass().getSimpleName()
                        + "  |  Delivery LKR " + strategy.getDeliveryFee()
                        + "  |  Min LKR " + strategy.getMinimumOrder()
                        + "  |  Discount " + strategy.getDiscountRate() + "%"
                        + "  |  Tax " + strategy.getTaxRate() + "%"
        );
    }

    public void loadProducts() {
        gridPanel.removeAll();

        try {
            List<Product> products = productService.searchProducts(
                    searchField.getText(),
                    selectedCategoryId
            );

            if (products.isEmpty()) {
                JLabel emptyLabel = new JLabel("No products found.");
                emptyLabel.setFont(UIConstants.SUBTITLE_FONT);
                emptyLabel.setForeground(UIConstants.TEXT_COLOR);
                gridPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                gridPanel.add(emptyLabel);
            } else {
                int columns = Math.min(4, Math.max(1, products.size()));
                gridPanel.setLayout(new GridLayout(0, columns, 16, 16));

                for (Product product : products) {
                    gridPanel.add(new ProductTilePanel(product, selection, onBuyNow));
                }

                int remainder = products.size() % columns;
                if (remainder != 0) {
                    for (int i = remainder; i < columns; i++) {
                        JPanel filler = new JPanel();
                        filler.setOpaque(false);
                        gridPanel.add(filler);
                    }
                }
            }

            gridPanel.revalidate();
            gridPanel.repaint();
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
