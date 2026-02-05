package nhom2.TranHuuKhang.validators.annotations;

import nhom2.TranHuuKhang.validators.ValidCategoryIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Annotation dùng để đánh dấu một field id category cần được kiểm tra tồn tại.
 */
@Target({FIELD, PARAMETER, METHOD})
@Retention(RUNTIME)
@Constraint(validatedBy = ValidCategoryIdValidator.class)
@Documented
public @interface ValidCategoryId {

    String message() default "Category id không hợp lệ hoặc không tồn tại";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

