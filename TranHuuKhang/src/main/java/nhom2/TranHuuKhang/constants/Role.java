package nhom2.TranHuuKhang.constants;

import lombok.AllArgsConstructor;

/**
 * Enum định nghĩa các role mặc định trong hệ thống.
 */
@AllArgsConstructor
public enum Role {
    USER("ROLE_USER"),
    ADMIN("ROLE_ADMIN");
    
    public final String value;
}
