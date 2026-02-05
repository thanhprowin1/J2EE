package nhom2.TranHuuKhang.entities;

import nhom2.TranHuuKhang.validators.annotations.ValidCategoryId;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Document(collection = "books")
@Builder
public class Book {
    @Id
    private String id;

    @NotBlank(message = "Tiêu đề sách không được để trống")
    @Size(max = 255, message = "Tiêu đề sách không được vượt quá 255 ký tự")
    private String title;

    @NotBlank(message = "Tác giả không được để trống")
    @Size(max = 255, message = "Tên tác giả không được vượt quá 255 ký tự")
    private String author;

    @NotNull(message = "Giá sách không được để trống")
    @Min(value = 0, message = "Giá sách phải lớn hơn hoặc bằng 0")
    private Double price;

    /**
     * Ảnh bìa sách (URL). Ưu tiên dùng URL để đơn giản (có thể là link ảnh public).
     * Có thể để trống -> UI sẽ hiển thị ảnh placeholder.
     */
    private String imageUrl;

    @DBRef
    @ToString.Exclude
    private Category category;

    /**
     * Quan hệ 1-n (logic) giữa Book và ItemInvoice trong MongoDB.
     * Mỗi ItemInvoice sẽ tham chiếu tới Book, và Book có thể tham chiếu
     * ngược danh sách ItemInvoice (lazy) để phù hợp với mô hình đề bài.
     */
    @DBRef(lazy = true)
    @ToString.Exclude
    @Builder.Default
    private List<ItemInvoice> itemInvoices = new ArrayList<>();

    /**
     * Hỗ trợ validate id danh mục khi binding từ form (category.id).
     */
    @ValidCategoryId
    public String getCategoryId() {
        return category != null ? category.getId() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return getId() != null && Objects.equals(getId(), book.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
