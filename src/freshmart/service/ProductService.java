package freshmart.service;

import freshmart.enums.StockStatus;
import freshmart.model.Category;
import freshmart.model.Product;
import freshmart.repository.CategoryRepository;
import freshmart.repository.ProductRepository;
import java.sql.SQLException;
import java.util.List;


public class ProductService {

    private final ProductRepository productRepository = new ProductRepository();
    private final CategoryRepository categoryRepository = new CategoryRepository();

    public List<Product> getAllProducts() {
        return searchProducts(null, null);
    }

    public List<Product> searchProducts(String searchText, Integer categoryId) {
        try {
            return productRepository.search(searchText, categoryId);
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not load products. Check that MySQL is running.",
                    ex
            );
        }
    }

    public List<Category> getAllCategories() {
        try {
            return categoryRepository.findAll();
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not load categories. Check that MySQL is running.",
                    ex
            );
        }
    }

    public void addProduct(String productName, Category category, String priceText, String quantityText) {
        Product product = buildProduct(0, productName, category, priceText, quantityText);
        try {
            productRepository.add(product);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not add product: " + ex.getMessage(), ex);
        }
    }

    public void updateProduct(
            int productId,
            String productName,
            Category category,
            String priceText,
            String quantityText
    ) {
        Product product = buildProduct(productId, productName, category, priceText, quantityText);
        try {
            productRepository.update(product);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update product: " + ex.getMessage(), ex);
        }
    }

    public void deleteProduct(int productId) {
        try {
            productRepository.delete(productId);
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not delete product. It may be used in an existing order.",
                    ex
            );
        }
    }

    private Product buildProduct(
            int productId,
            String productName,
            Category category,
            String priceText,
            String quantityText
    ) {
        productName = productName == null ? "" : productName.trim();
        priceText = priceText == null ? "" : priceText.trim();
        quantityText = quantityText == null ? "" : quantityText.trim();

        if (productName.isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Please select a category.");
        }

        double unitPrice;
        int quantity;

        try {
            unitPrice = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Unit price must be a valid number.");
        }

        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Stock quantity must be a whole number.");
        }

        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than 0.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }

        StockStatus status = StockStatus.fromQuantity(quantity);

        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(productName);
        product.setCategoryId(category.getCategoryId());
        product.setCategoryName(category.getCategoryName());
        product.setUnitPrice(unitPrice);
        product.setStockQuantity(quantity);
        product.setStockStatus(status);
        return product;
    }
}
