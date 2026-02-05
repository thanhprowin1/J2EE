package nhom2.TranHuuKhang.daos;

import nhom2.TranHuuKhang.entities.Book;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Item: đại diện cho một sản phẩm trong giỏ hàng.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    /**
     * Sản phẩm (Book) được thêm vào giỏ.
     */
    private Book book;

    /**
     * Số lượng của sản phẩm trong giỏ.
     */
    private int quantity;

    /**
     * Lấy thành tiền của Item = price * quantity.
     */
    public double getAmount() {
        if (book == null || book.getPrice() == null) {
            return 0.0;
        }
        return book.getPrice() * quantity;
    }
}

