package nhom2.TranHuuKhang.viewmodels;

import nhom2.TranHuuKhang.entities.Book;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/**
 * ViewModel cho GET operations của Book.
 * Sử dụng để trả về thông tin sách khi đọc dữ liệu.
 */
@Builder
public record BookGetVm(
        String id,
        String title,
        String author,
        Double price,
        String imageUrl,
        String category
) {
    /**
     * Chuyển đổi từ Book entity sang BookGetVm.
     * 
     * @param book Book entity cần chuyển đổi
     * @return BookGetVm instance
     */
    public static BookGetVm from(@NotNull Book book) {
        return BookGetVm.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .price(book.getPrice())
                .imageUrl(book.getImageUrl())
                .category(book.getCategory() != null ? book.getCategory().getName() : null)
                .build();
    }
}
