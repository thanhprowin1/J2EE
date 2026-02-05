package nhom2.TranHuuKhang.controllers;

import nhom2.TranHuuKhang.entities.Book;
import nhom2.TranHuuKhang.entities.Category;
import nhom2.TranHuuKhang.services.BookService;
import nhom2.TranHuuKhang.services.CategoryService;
import nhom2.TranHuuKhang.viewmodels.BookGetVm;
import nhom2.TranHuuKhang.viewmodels.BookPostVm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * API Controller để xử lý các yêu cầu REST API liên quan đến sách.
 * 
 * @RestController: Đánh dấu lớp là một điều khiển của Spring Boot để xử lý
 * yêu cầu và trả về đáp ứng dưới dạng dữ liệu hoặc định dạng khác.
 * 
 * @CrossOrigin("*"): Cho phép yêu cầu gọi từ bất kỳ nguồn nào, không bị
 * hạn chế bởi chính sách cùng nguồn của trình duyệt.
 * 
 * @RequestMapping("/api/v1/books"): Xác định đường dẫn URI mà
 * ApiController lắng nghe để xử lý yêu cầu liên quan đến sách trong phiên bản
 * API v1 của ứng dụng.
 */
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class ApiController {

    private final BookService bookService;
    private final CategoryService categoryService;

    /**
     * Lấy danh sách tất cả sách với phân trang.
     * 
     * @param pageNo Số trang (mặc định: 0)
     * @param pageSize Kích thước trang (mặc định: 20)
     * @param sortBy Trường sắp xếp (mặc định: "id")
     * @return Danh sách BookGetVm
     */
    @GetMapping
    public ResponseEntity<List<BookGetVm>> getAllBooks(
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        Page<Book> page = bookService.getBooksPage(pageNo, pageSize, sortBy);
        List<BookGetVm> books = page.getContent().stream()
                .map(BookGetVm::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(books);
    }

    /**
     * Lấy thông tin sách theo ID.
     * 
     * @param id ID của sách
     * @return BookGetVm hoặc 404 nếu không tìm thấy
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookGetVm> getBookById(@PathVariable String id) {
        Optional<Book> bookOpt = bookService.getBookById(id);
        if (bookOpt.isPresent()) {
            return ResponseEntity.ok(BookGetVm.from(bookOpt.get()));
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Tìm kiếm sách theo từ khóa.
     * 
     * @param keyword Từ khóa tìm kiếm
     * @return Danh sách BookGetVm
     */
    @GetMapping("/search")
    public ResponseEntity<List<BookGetVm>> searchBooks(@RequestParam String keyword) {
        List<Book> books = bookService.searchBook(keyword);
        List<BookGetVm> result = books.stream()
                .map(BookGetVm::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Tạo mới một cuốn sách.
     * 
     * @param bookPostVm Dữ liệu sách cần tạo
     * @return BookGetVm của sách vừa tạo hoặc 400 nếu có lỗi validation
     */
    @PostMapping
    public ResponseEntity<BookGetVm> createBook(@Valid @RequestBody BookPostVm bookPostVm) {
        // Tìm category theo categoryId
        Optional<Category> categoryOpt = categoryService.getCategoryById(bookPostVm.categoryId());
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Tạo Book entity từ BookPostVm
        Book book = Book.builder()
                .title(bookPostVm.title())
                .author(bookPostVm.author())
                .price(bookPostVm.price())
                .imageUrl(bookPostVm.imageUrl())
                .category(categoryOpt.get())
                .build();

        // Lưu sách
        bookService.addBook(book);

        // Trả về BookGetVm
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BookGetVm.from(book));
    }

    /**
     * Cập nhật thông tin sách.
     * 
     * @param id ID của sách cần cập nhật
     * @param bookPostVm Dữ liệu sách cần cập nhật
     * @return BookGetVm của sách đã cập nhật hoặc 404 nếu không tìm thấy
     */
    @PutMapping("/{id}")
    public ResponseEntity<BookGetVm> updateBook(
            @PathVariable String id,
            @Valid @RequestBody BookPostVm bookPostVm) {
        Optional<Book> existingBookOpt = bookService.getBookById(id);
        if (existingBookOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Tìm category theo categoryId
        Optional<Category> categoryOpt = categoryService.getCategoryById(bookPostVm.categoryId());
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Cập nhật thông tin sách
        Book existingBook = existingBookOpt.get();
        existingBook.setTitle(bookPostVm.title());
        existingBook.setAuthor(bookPostVm.author());
        existingBook.setPrice(bookPostVm.price());
        existingBook.setImageUrl(bookPostVm.imageUrl());
        existingBook.setCategory(categoryOpt.get());

        // Lưu sách đã cập nhật
        bookService.updateBook(existingBook);

        // Trả về BookGetVm
        return ResponseEntity.ok(BookGetVm.from(existingBook));
    }

    /**
     * Xóa sách theo ID.
     * 
     * @param id ID của sách cần xóa
     * @return 204 No Content nếu xóa thành công, 404 nếu không tìm thấy
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        Optional<Book> bookOpt = bookService.getBookById(id);
        if (bookOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        bookService.deleteBookById(id);
        return ResponseEntity.noContent().build();
    }
}
