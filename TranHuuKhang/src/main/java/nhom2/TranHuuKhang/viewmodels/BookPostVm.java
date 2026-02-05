package nhom2.TranHuuKhang.viewmodels;

import nhom2.TranHuuKhang.entities.Book;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/**
 * ViewModel cho POST operations của Book.
 * Sử dụng để nhận dữ liệu khi tạo mới hoặc cập nhật sách.
 */
@Builder
public record BookPostVm(
        String title,
        String author,
        Double price,
        String imageUrl,
        String categoryId
) {
    /**
     * Chuyển đổi từ Book entity sang BookPostVm.
     * 
     * @param book Book entity cần chuyển đổi
     * @return BookPostVm instance
     */
    public static BookPostVm from(@NotNull Book book) {
        return new BookPostVm(
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getImageUrl(),
                book.getCategory() != null ? book.getCategory().getId() : null
        );
    }
}
