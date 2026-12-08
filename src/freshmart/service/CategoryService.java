package freshmart.service;

import freshmart.model.Category;
import freshmart.repository.CategoryRepository;
import java.sql.SQLException;
import java.util.List;


public class CategoryService {

    private final CategoryRepository categoryRepository = new CategoryRepository();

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
}
