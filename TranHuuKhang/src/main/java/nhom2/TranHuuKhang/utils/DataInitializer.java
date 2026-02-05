package nhom2.TranHuuKhang.utils;

import nhom2.TranHuuKhang.constants.Role;
import nhom2.TranHuuKhang.entities.User;
import nhom2.TranHuuKhang.repositories.IRoleRepository;
import nhom2.TranHuuKhang.repositories.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Component tự động khởi tạo dữ liệu mẫu khi ứng dụng khởi động.
 * Tạo các roles mặc định nếu chưa tồn tại và gán roles cho user hiện có.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final IRoleRepository roleRepository;
    private final IUserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        assignRolesToExistingUsers();
        assignAdminRoleToSpecificUser("hutech1");
    }

    /**
     * Khởi tạo các roles mặc định nếu chưa tồn tại.
     */
    private void initializeRoles() {
        log.info("Đang kiểm tra và khởi tạo roles...");

        // Tạo ROLE_USER nếu chưa tồn tại
        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            nhom2.TranHuuKhang.entities.Role userRole = nhom2.TranHuuKhang.entities.Role.builder()
                    .name("ROLE_USER")
                    .description("Role mặc định cho người dùng")
                    .build();
            roleRepository.save(userRole);
            log.info("Đã tạo role: ROLE_USER");
        } else {
            log.info("Role ROLE_USER đã tồn tại");
        }

        // Tạo ROLE_ADMIN nếu chưa tồn tại
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            nhom2.TranHuuKhang.entities.Role adminRole = nhom2.TranHuuKhang.entities.Role.builder()
                    .name("ROLE_ADMIN")
                    .description("Role quản trị viên")
                    .build();
            roleRepository.save(adminRole);
            log.info("Đã tạo role: ROLE_ADMIN");
        } else {
            log.info("Role ROLE_ADMIN đã tồn tại");
        }

        log.info("Hoàn tất khởi tạo roles");
    }

    /**
     * Gán role mặc định ROLE_USER cho tất cả user hiện có chưa có roles.
     * Script này sẽ chạy tự động khi ứng dụng khởi động.
     */
    private void assignRolesToExistingUsers() {
        log.info("Đang kiểm tra và gán roles cho user hiện có...");
        
        // Lấy role ROLE_USER
        Optional<nhom2.TranHuuKhang.entities.Role> userRoleOpt = roleRepository.findByName(Role.USER.value);
        if (userRoleOpt.isEmpty()) {
            log.warn("Không tìm thấy role ROLE_USER. Vui lòng đảm bảo roles đã được khởi tạo.");
            return;
        }
        
        nhom2.TranHuuKhang.entities.Role userRole = userRoleOpt.get();
        
        // Lấy tất cả user từ database
        List<User> allUsers = userRepository.findAll();
        log.info("Tìm thấy {} user trong database", allUsers.size());
        
        int assignedCount = 0;
        int skippedCount = 0;
        
        for (User user : allUsers) {
            Set<nhom2.TranHuuKhang.entities.Role> roles = user.getRoles();
            
            // Nếu user chưa có roles hoặc roles rỗng
            if (roles == null || roles.isEmpty()) {
                // Khởi tạo Set roles mới
                roles = new HashSet<>();
                roles.add(userRole);
                user.setRoles(roles);
                userRepository.save(user);
                assignedCount++;
                log.info("Đã gán role ROLE_USER cho user: {}", user.getUsername());
            } else {
                // Kiểm tra xem user đã có ROLE_USER chưa
                boolean hasUserRole = roles.stream()
                        .anyMatch(role -> Role.USER.value.equals(role.getName()));
                
                if (!hasUserRole) {
                    // Thêm ROLE_USER vào roles hiện có
                    roles.add(userRole);
                    user.setRoles(roles);
                    userRepository.save(user);
                    assignedCount++;
                    log.info("Đã thêm role ROLE_USER cho user: {} (user đã có {} roles khác)", 
                            user.getUsername(), roles.size() - 1);
                } else {
                    skippedCount++;
                    log.debug("User {} đã có role ROLE_USER, bỏ qua", user.getUsername());
                }
            }
        }
        
        log.info("Hoàn tất gán roles: {} user đã được gán role, {} user đã có role", 
                assignedCount, skippedCount);
    }

    /**
     * Gán role ROLE_ADMIN cho user cụ thể.
     * @param username Tên user cần gán role admin
     */
    private void assignAdminRoleToSpecificUser(String username) {
        log.info("Đang kiểm tra và gán role ADMIN cho user: {}", username);
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User {} không tồn tại trong database", username);
            return;
        }
        
        // Lấy role ROLE_ADMIN
        Optional<nhom2.TranHuuKhang.entities.Role> adminRoleOpt = roleRepository.findByName(Role.ADMIN.value);
        if (adminRoleOpt.isEmpty()) {
            log.warn("Không tìm thấy role ROLE_ADMIN. Vui lòng đảm bảo roles đã được khởi tạo.");
            return;
        }
        
        nhom2.TranHuuKhang.entities.Role adminRole = adminRoleOpt.get();
        
        // Khởi tạo Set roles nếu chưa có
        Set<nhom2.TranHuuKhang.entities.Role> roles = user.getRoles();
        if (roles == null) {
            roles = new HashSet<>();
        }
        
        // Kiểm tra xem user đã có ROLE_ADMIN chưa
        boolean hasAdminRole = roles.stream()
                .anyMatch(role -> Role.ADMIN.value.equals(role.getName()));
        
        if (!hasAdminRole) {
            // Thêm ROLE_ADMIN vào roles
            roles.add(adminRole);
            user.setRoles(roles);
            userRepository.save(user);
            log.info("Đã gán role ROLE_ADMIN cho user: {}", username);
        } else {
            log.info("User {} đã có role ROLE_ADMIN", username);
        }
    }
}
