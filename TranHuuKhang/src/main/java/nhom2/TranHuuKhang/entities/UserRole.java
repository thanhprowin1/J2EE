package nhom2.TranHuuKhang.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity để lưu quan hệ giữa User và Role trong MongoDB.
 * Tương tự như bảng user_role trong SQL.
 */
@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "user_role")
public class UserRole {

    @Id
    private String id;

    /**
     * User trong quan hệ.
     */
    @DBRef
    @ToString.Exclude
    private User user;

    /**
     * Role trong quan hệ.
     */
    @DBRef
    @ToString.Exclude
    private Role role;

    /**
     * Thời điểm gán role cho user.
     */
    @Builder.Default
    private LocalDateTime assignedAt = LocalDateTime.now();

    /**
     * Ghi chú (optional).
     */
    private String note;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserRole userRole = (UserRole) o;
        return getId() != null && Objects.equals(getId(), userRole.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
