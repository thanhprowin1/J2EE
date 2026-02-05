package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository extends MongoRepository<Role, String> {
    Optional<Role> findByName(String name);
    
    /**
     * Tìm role theo id.
     * @param id ID của role (String trong MongoDB)
     * @return Optional chứa Role nếu tìm thấy
     */
    Optional<Role> findById(String id);
}
