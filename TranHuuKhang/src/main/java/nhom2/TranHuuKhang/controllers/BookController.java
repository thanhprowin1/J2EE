package nhom2.TranHuuKhang.controllers;

import nhom2.TranHuuKhang.entities.Book;
import nhom2.TranHuuKhang.services.CartService;
import nhom2.TranHuuKhang.services.BookService;
import nhom2.TranHuuKhang.services.CategoryService;
import nhom2.TranHuuKhang.services.FileStorageService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CartService cartService;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    @GetMapping
    public String showAllBooks(Model model,
                               @RequestParam(defaultValue = "0") int pageNo,
                               @RequestParam(defaultValue = "20") int pageSize,
                               @RequestParam(defaultValue = "id") String sortBy) {
        Page<Book> page = bookService.getBooksPage(pageNo, pageSize, sortBy);
        model.addAttribute("books", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", Math.max(0, page.getTotalPages() - 1));
        model.addAttribute("sortBy", sortBy);
        return "book/list";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                          BindingResult bindingResult,
                          Model model,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        // Nếu có lỗi validate, quay lại form và hiển thị lỗi
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }

        // Nếu upload file, lưu và set imageUrl
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String uploadedPath = fileStorageService.save(imageFile);
                book.setImageUrl(uploadedPath);
            } catch (IOException e) {
                bindingResult.rejectValue("imageUrl", "upload_error", "Upload ảnh thất bại: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/add";
            }
        }

        // MongoDB auto-generates id when null/empty
        if (book.getId() != null && book.getId().isBlank()) {
            book.setId(null);
        }
        if (book.getId() == null || bookService.getBookById(book.getId()).isEmpty()) {
            bookService.addBook(book);
        }
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(Model model, @PathVariable String id) {
        var book = bookService.getBookById(id).orElse(null);
        model.addAttribute("book", book != null ? book : new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    @PostMapping("/edit")
    public String editBook(@ModelAttribute("book") Book book,
                           BindingResult bindingResult,
                           Model model,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        // Nếu upload file mới, lưu lại và gán imageUrl
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String uploadedPath = fileStorageService.save(imageFile);
                book.setImageUrl(uploadedPath);
            } catch (IOException e) {
                bindingResult.rejectValue("imageUrl", "upload_error", "Upload ảnh thất bại: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return "book/edit";
            }
        }
        bookService.updateBook(book);
        return "redirect:/books";
    }

    @GetMapping("/search")
    public String searchBook(
            @NotNull Model model,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.searchBook(keyword));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages",
                bookService
                        .getAllBooks(pageNo, pageSize, sortBy)
                        .size() / pageSize);
        model.addAttribute("categories",
                categoryService.getAllCategories());
        return "book/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable String id) {
        if (bookService.getBookById(id).isPresent()) {
            bookService.deleteBookById(id);
        }
        return "redirect:/books";
    }

    /**
     * Thêm một sản phẩm vào giỏ hàng và lưu trong Session.
     */
    @GetMapping("/addToCart/{id}")
    public String addToCart(@PathVariable String id, HttpSession session) {
        bookService.getBookById(id).ifPresent(book -> cartService.addBookToCart(session, book));
        return "redirect:/books";
    }
}
