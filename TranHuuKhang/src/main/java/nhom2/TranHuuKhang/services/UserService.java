package nhom2.TranHuuKhang.services;

import nhom2.TranHuuKhang.constants.Provider;
import nhom2.TranHuuKhang.constants.Role;
import nhom2.TranHuuKhang.entities.User;
import nhom2.TranHuuKhang.repositories.IRoleRepository;
import nhom2.TranHuuKhang.repositories.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Slf4j
public class UserService implements UserDetailsService {
    @Autowired
    private IUserRepository userRepository;
    
    @Autowired
    private IRoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired(required = false)
    private MongoTemplate mongoTemplate;

    /**
     * Lưu user vào database. Mã hóa password trước khi lưu.
     * Lưu ý: MongoDB không hỗ trợ @Transactional như JPA.
     * Để gán role mặc định, gọi setDefaultRole() riêng sau khi save.
     */
    public void save(@NotNull User user) {
        // Mã hóa password trước khi lưu vào database
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            // Chỉ mã hóa nếu password chưa được mã hóa (BCrypt hash bắt đầu bằng $2a$)
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            log.info("Encoding password for user: {}", user.getUsername());
            user.setPassword(encodedPassword);
        }
        
        userRepository.save(user);
        log.info("User saved successfully: {}", user.getUsername());
    }

    /**
     * Gán role mặc định ROLE_USER cho user.
     * Sử dụng các phương thức được định nghĩa trong userRepository và roleRepository.
     */
    public void setDefaultRole(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            return;
        }
        
        Optional<nhom2.TranHuuKhang.entities.Role> userRoleOpt = roleRepository.findByName(Role.USER.value);
        if (userRoleOpt.isPresent()) {
            if (user.getRoles() == null) {
                user.setRoles(new HashSet<>());
            }
            // Kiểm tra xem user đã có role này chưa (so sánh theo name thay vì object reference)
            boolean hasRole = user.getRoles().stream()
                    .anyMatch(role -> Role.USER.value.equals(role.getName()));
            if (!hasRole) {
                user.getRoles().add(userRoleOpt.get());
                userRepository.save(user);
                log.info("Đã gán role mặc định {} cho user {}", Role.USER.value, username);
            } else {
                log.info("User {} đã có role {}", username, Role.USER.value);
            }
        } else {
            log.warn("Không tìm thấy role {} trong database. Vui lòng đảm bảo DataInitializer đã chạy.", Role.USER.value);
        }
    }

    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        return userRepository.findByUsername(username);
    }

    /**
     * Gán role cho user theo tên role.
     * @param username Tên user cần gán role
     * @param roleName Tên role cần gán (ví dụ: "ROLE_USER", "ROLE_ADMIN")
     */
    public void assignRoleToUser(String username, String roleName) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            return;
        }
        
        Optional<nhom2.TranHuuKhang.entities.Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            log.warn("Role not found: {}", roleName);
            return;
        }
        
        nhom2.TranHuuKhang.entities.Role role = roleOpt.get();
        
        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }
        
        // Kiểm tra xem user đã có role này chưa
        boolean hasRole = user.getRoles().stream()
                .anyMatch(r -> roleName.equals(r.getName()));
        
        if (!hasRole) {
            user.getRoles().add(role);
            userRepository.save(user);
            log.info("Đã gán role {} cho user {}", roleName, username);
        } else {
            log.info("User {} đã có role {}", username, roleName);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user by username: {}", username);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("User not found: {}", username);
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        log.info("User found: {}, password starts with: {}", username, 
                user.getPassword() != null && user.getPassword().length() > 10 ? 
                user.getPassword().substring(0, 10) : "null");
        
        // Đảm bảo roles được load từ MongoDB (force resolve DBRef)
        // Nếu roles null hoặc empty, có thể DBRef chưa được resolve
        Set<nhom2.TranHuuKhang.entities.Role> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            log.warn("User {} has no roles assigned! Attempting to reload...", username);
            // Thử reload user với MongoTemplate để đảm bảo DBRef được resolve
            if (mongoTemplate != null) {
                Query query = new Query(Criteria.where("username").is(username));
                User reloadedUser = mongoTemplate.findOne(query, User.class);
                if (reloadedUser != null) {
                    roles = reloadedUser.getRoles();
                    user.setRoles(roles);
                    log.info("Reloaded user {} with roles: {}", username, 
                            roles != null && !roles.isEmpty() ? 
                            roles.stream().map(nhom2.TranHuuKhang.entities.Role::getName).toList() : "none");
                }
            }
        } else {
            log.info("User {} has {} roles: {}", username, roles.size(), 
                    roles.stream().map(nhom2.TranHuuKhang.entities.Role::getName).toList());
        }
        
        // Lấy authorities từ user
        var authorities = user.getAuthorities();
        log.info("User {} authorities: {}", username, 
                authorities.stream().map(auth -> auth.getAuthority()).toList());
        
        // Trả về UserDetails builder như code mẫu, nhưng vẫn có thể trả về User entity vì nó implement UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    public void saveOauthUser(String email, @NotNull String username) {
        if (userRepository.findByUsername(username) != null) {
            return;
        }
        var user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(username));
        user.setProvider(Provider.GOOGLE.value);
        
        // Gán role mặc định ROLE_USER cho OAuth user
        Optional<nhom2.TranHuuKhang.entities.Role> userRoleOpt = roleRepository.findByName(Role.USER.value);
        if (userRoleOpt.isPresent()) {
            Set<nhom2.TranHuuKhang.entities.Role> roles = new HashSet<>();
            roles.add(userRoleOpt.get());
            user.setRoles(roles);
            log.info("Đã gán role mặc định {} cho OAuth user {}", Role.USER.value, username);
        }
        
        userRepository.save(user);
        log.info("OAuth user saved: {}", username);
    }
}

