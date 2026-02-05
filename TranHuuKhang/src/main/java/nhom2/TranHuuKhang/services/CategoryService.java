package nhom2.TranHuuKhang.services;

import nhom2.TranHuuKhang.entities.Category;
import nhom2.TranHuuKhang.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * CategoryService: cung cấp các thao tác thêm, sửa, xoá, truy vấn Category.
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ICategoryRepository categoryRepository;

    /**
     * Lấy toàn bộ danh mục.
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Tìm Category theo id.
     */
    public Optional<Category> getCategoryById(String id) {
        return categoryRepository.findById(id);
    }

    /**
     * Thêm mới Category.
     */
    public Category addCategory(Category category) {
        // Nếu id rỗng cho phép MongoDB tự sinh (nếu bạn dùng ObjectId)
        if (category.getId() != null && category.getId().isBlank()) {
            category.setId(null);
        }
        return categoryRepository.save(category);
    }

    /**
     * Cập nhật Category (nếu tồn tại).
     */
    public Category updateCategory(Category category) {
        if (category.getId() == null) {
            throw new IllegalArgumentException("Category id must not be null when updating");
        }
        Category existing = categoryRepository.findById(category.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + category.getId()));

        existing.setName(category.getName());
        return categoryRepository.save(existing);
    }

    /**
     * Xoá Category theo id.
     */
    public void deleteCategoryById(String id) {
        categoryRepository.deleteById(id);
    }
}

