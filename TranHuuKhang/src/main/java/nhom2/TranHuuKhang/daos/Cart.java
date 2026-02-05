package nhom2.TranHuuKhang.daos;

import nhom2.TranHuuKhang.entities.Book;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cart: lưu thông tin giỏ hàng và các behavior thao tác với giỏ.
 */
public class Cart {

    /**
     * Lưu các Item trong giỏ, key là id của Book.
     */
    private final Map<String, Item> items = new LinkedHashMap<>();

    /**
     * Lấy danh sách Item (để hiển thị ra view).
     */
    @Getter
    private Collection<Item> itemList = items.values();

    /**
     * Thêm 1 sản phẩm vào giỏ (mặc định quantity = 1).
     */
    public void addItem(Book book) {
        addItem(book, 1);
    }

    /**
     * Thêm sản phẩm với số lượng tùy ý.
     */
    public void addItem(Book book, int quantity) {
        if (book == null || book.getId() == null) return;
        Item existing = items.get(book.getId());
        if (existing == null) {
            items.put(book.getId(), new Item(book, Math.max(quantity, 1)));
        } else {
            existing.setQuantity(existing.getQuantity() + Math.max(quantity, 1));
        }
        itemList = new ArrayList<>(items.values());
    }

    /**
     * Xóa một sản phẩm khỏi giỏ theo id.
     */
    public void removeItem(String bookId) {
        if (bookId == null) return;
        items.remove(bookId);
        itemList = new ArrayList<>(items.values());
    }

    /**
     * Xóa toàn bộ giỏ hàng.
     */
    public void clear() {
        items.clear();
        itemList = new ArrayList<>();
    }

    /**
     * Tổng số lượng sản phẩm trong giỏ.
     */
    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    /**
     * Tổng tiền của giỏ hàng.
     */
    public double getTotalAmount() {
        return items.values().stream()
                .mapToDouble(Item::getAmount)
                .sum();
    }
}

