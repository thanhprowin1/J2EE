package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.User;
import nhom2.TranHuuKhang.entities.UserRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IUserRoleRepository extends MongoRepository<UserRole, String> {
    
    /**
     * Tìm tất cả UserRole của một user.
     */
    List<UserRole> findByUser(User user);
    
    /**
     * Tìm tất cả UserRole của một role.
     */
    List<UserRole> findByRole(nhom2.TranHuuKhang.entities.Role role);
    
    /**
     * Tìm UserRole cụ thể theo user và role.
     */
    Optional<UserRole> findByUserAndRole(User user, nhom2.TranHuuKhang.entities.Role role);
    
    /**
     * Xóa tất cả UserRole của một user.
     */
    void deleteByUser(User user);
    
    /**
     * Xóa tất cả UserRole của một role.
     */
    void deleteByRole(nhom2.TranHuuKhang.entities.Role role);
}
