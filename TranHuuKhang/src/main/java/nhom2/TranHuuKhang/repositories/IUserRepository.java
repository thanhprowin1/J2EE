package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserRepository extends MongoRepository<User, String> {
    User findByUsername(String username);
}

