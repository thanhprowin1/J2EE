package nhom2.TranHuuKhang.services;

import nhom2.TranHuuKhang.entities.Book;
import nhom2.TranHuuKhang.entities.Category;
import nhom2.TranHuuKhang.repositories.IBookRepository;
import nhom2.TranHuuKhang.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookService {
    private final IBookRepository bookRepository;
    private final ICategoryRepository categoryRepository;

    public Page<Book> getBooksPage(int pageNo, int pageSize, String sortBy) {
        return bookRepository.findAll(PageRequest.of(pageNo, pageSize, Sort.by(sortBy)));
    }

    public List<Book> getAllBooks(int pageNo, int pageSize, String sortBy) {
        return bookRepository.findAllBooks(pageNo, pageSize, sortBy);
    }

    public Optional<Book> getBookById(String id) {
        return bookRepository.findById(id);
    }

    public List<Book> searchBook(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }

        // Tìm theo title hoặc author
        List<Book> booksByTitleOrAuthor = bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword);

        // Tìm các category có name chứa keyword
        List<Category> allCategories = categoryRepository.findAll();
        List<Category> matchingCategories = allCategories.stream()
                .filter(cat -> cat.getName() != null &&
                               cat.getName().toLowerCase().contains(keyword.toLowerCase()))
                .toList();

        // Tìm books theo categories
        List<Book> booksByCategory = matchingCategories.isEmpty()
                ? new ArrayList<>()
                : bookRepository.findByCategoryIn(matchingCategories);

        // Gộp kết quả, loại bỏ trùng (dựa trên equals/hashCode của Book -> id)
        Set<Book> uniqueBooks = new LinkedHashSet<>(booksByTitleOrAuthor);
        uniqueBooks.addAll(booksByCategory);

        return new ArrayList<>(uniqueBooks);
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public void updateBook(Book book) {
        if (book.getId() == null) return;
        Book existingBook = bookRepository.findById(book.getId()).orElse(null);
        if (existingBook == null) return;
        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPrice(book.getPrice());
        existingBook.setImageUrl(book.getImageUrl());
        existingBook.setCategory(book.getCategory());
        bookRepository.save(existingBook);
    }

    public void deleteBookById(String id) {
        bookRepository.deleteById(id);
    }
}
