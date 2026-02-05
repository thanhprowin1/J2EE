package nhom2.TranHuuKhang.services;

import nhom2.TranHuuKhang.entities.Role;
import nhom2.TranHuuKhang.entities.User;
import nhom2.TranHuuKhang.entities.UserRole;
import nhom2.TranHuuKhang.repositories.IRoleRepository;
import nhom2.TranHuuKhang.repositories.IUserRepository;
import nhom2.TranHuuKhang.repositories.IUserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service để quản lý quan hệ User-Role trong MongoDB.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserRoleService {

    private final IUserRoleRepository userRoleRepository;
    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;

    /**
     * Gán role cho user và lưu vào collection user_role.
     * @param username Tên user
     * @param roleName Tên role (ví dụ: "ROLE_USER", "ROLE_ADMIN")
     * @return UserRole đã tạo hoặc null nếu thất bại
     */
    public UserRole assignRoleToUser(String username, String roleName) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            return null;
        }

        Optional<Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            log.warn("Role not found: {}", roleName);
            return null;
        }

        Role role = roleOpt.get();

        // Kiểm tra xem đã có quan hệ chưa
        Optional<UserRole> existing = userRoleRepository.findByUserAndRole(user, role);
        if (existing.isPresent()) {
            log.info("User {} đã có role {} rồi", username, roleName);
            return existing.get();
        }

        // Tạo mới UserRole
        UserRole userRole = UserRole.builder()
                .user(user)
                .role(role)
                .assignedAt(LocalDateTime.now())
                .build();

        userRole = userRoleRepository.save(userRole);
        log.info("Đã gán role {} cho user {} và lưu vào collection user_role", roleName, username);
        return userRole;
    }

    /**
     * Xóa role khỏi user (xóa trong collection user_role).
     */
    public boolean removeRoleFromUser(String username, String roleName) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            return false;
        }

        Optional<Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            log.warn("Role not found: {}", roleName);
            return false;
        }

        Role role = roleOpt.get();
        Optional<UserRole> userRoleOpt = userRoleRepository.findByUserAndRole(user, role);
        
        if (userRoleOpt.isPresent()) {
            userRoleRepository.delete(userRoleOpt.get());
            log.info("Đã xóa role {} khỏi user {} trong collection user_role", roleName, username);
            return true;
        } else {
            log.info("User {} không có role {} trong collection user_role", username, roleName);
            return false;
        }
    }

    /**
     * Lấy tất cả UserRole của một user.
     */
    public List<UserRole> getUserRoles(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            return List.of();
        }
        return userRoleRepository.findByUser(user);
    }

    /**
     * Lấy tất cả UserRole của một role.
     */
    public List<UserRole> getRoleUsers(String roleName) {
        Optional<Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            log.warn("Role not found: {}", roleName);
            return List.of();
        }
        return userRoleRepository.findByRole(roleOpt.get());
    }

    /**
     * Lấy tất cả UserRole.
     */
    public List<UserRole> getAllUserRoles() {
        return userRoleRepository.findAll();
    }

    /**
     * Kiểm tra user có role hay không.
     */
    public boolean hasRole(String username, String roleName) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return false;
        }

        Optional<Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            return false;
        }

        return userRoleRepository.findByUserAndRole(user, roleOpt.get()).isPresent();
    }
}
