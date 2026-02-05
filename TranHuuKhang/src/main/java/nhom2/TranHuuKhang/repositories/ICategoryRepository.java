package nhom2.TranHuuKhang.repositories;
import nhom2.TranHuuKhang.entities.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ICategoryRepository extends MongoRepository<Category, String> {
}