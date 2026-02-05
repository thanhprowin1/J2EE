package nhom2.TranHuuKhang.validators;

import nhom2.TranHuuKhang.services.UserService;
import nhom2.TranHuuKhang.validators.annotations.ValidUsername;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ValidUsernameValidator implements ConstraintValidator<ValidUsername, String> {

    private final UserService userService;

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // Username hợp lệ nếu chưa tồn tại trong CSDL (trả về null)
        return userService.findByUsername(username) == null;
    }
}



