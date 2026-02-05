package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.Book;
import nhom2.TranHuuKhang.entities.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IBookRepository extends MongoRepository<Book, String> {

    // Tìm theo title hoặc author chứa keyword (không phân biệt hoa thường)
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

    // Tìm sách theo danh sách category (category là DBRef)
    List<Book> findByCategoryIn(List<Category> categories);

    default List<Book> findAllBooks(Integer pageNo,
                                    Integer pageSize,
                                    String sortBy) {
        Page<Book> page = findAll(PageRequest.of(pageNo,
                pageSize,
                Sort.by(sortBy)));
        return page.getContent();
    }
}