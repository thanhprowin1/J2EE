package nhom2.TranHuuKhang.validators;

import nhom2.TranHuuKhang.services.CategoryService;
import nhom2.TranHuuKhang.validators.annotations.ValidCategoryId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Kiểm tra id Category có hợp lệ và tồn tại trong CSDL không.
 */
@Component
@RequiredArgsConstructor
public class ValidCategoryIdValidator implements ConstraintValidator<ValidCategoryId, String> {

    private final CategoryService categoryService;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Không chấp nhận null hoặc chuỗi rỗng
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        // Kiểm tra Category có tồn tại trong CSDL hay không
        return categoryService.getCategoryById(value).isPresent();
    }
}

