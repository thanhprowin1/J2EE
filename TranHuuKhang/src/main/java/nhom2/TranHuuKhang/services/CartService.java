package nhom2.TranHuuKhang.services;

import nhom2.TranHuuKhang.daos.Cart;
import nhom2.TranHuuKhang.daos.Item;
import nhom2.TranHuuKhang.entities.Book;
import nhom2.TranHuuKhang.entities.Invoice;
import nhom2.TranHuuKhang.entities.ItemInvoice;
import nhom2.TranHuuKhang.repositories.IInvoiceRepository;
import nhom2.TranHuuKhang.repositories.IItemInvoiceRepository;
import nhom2.TranHuuKhang.entities.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CartService: thực hiện các thao tác với giỏ hàng trong Session.
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private static final String SESSION_CART_KEY = "CART_SESSION";

    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;

    /**
     * Lấy giỏ hàng từ Session.
     * Nếu chưa có thì khởi tạo mới và lưu vào Session.
     */
    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    /**
     * Cập nhật giỏ hàng trong Session.
     */
    public void updateCart(HttpSession session, Cart cart) {
        session.setAttribute(SESSION_CART_KEY, cart);
    }

    /**
     * Xóa giỏ hàng khỏi Session.
     */
    public void clearCart(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
    }

    /**
     * Thêm một Book vào giỏ (mặc định +1).
     */
    public void addBookToCart(HttpSession session, Book book) {
        Cart cart = getCart(session);
        cart.addItem(book);
        updateCart(session, cart);
    }

    /**
     * Xóa một Book khỏi giỏ theo id.
     */
    public void removeBookFromCart(HttpSession session, String bookId) {
        Cart cart = getCart(session);
        cart.removeItem(bookId);
        updateCart(session, cart);
    }

    /**
     * Tổng số lượng sản phẩm trong giỏ.
     */
    public int getTotalQuantity(HttpSession session) {
        return getCart(session).getTotalQuantity();
    }

    /**
     * Tổng giá trị giỏ hàng.
     */
    public double getTotalAmount(HttpSession session) {
        return getCart(session).getTotalAmount();
    }

    /**
     * Lưu giỏ hàng hiện tại thành một hóa đơn (Invoice) và các dòng chi tiết (ItemInvoice)
     * vào MongoDB, sau đó xóa giỏ hàng trong Session.
     *
     * @return hóa đơn vừa được lưu, hoặc null nếu giỏ hàng trống.
     */
    public Invoice checkout(HttpSession session) {
        Cart cart = getCart(session);
        if (cart.getItemList() == null || cart.getItemList().isEmpty()) {
            return null;
        }

        // 1. Lấy user đang đăng nhập (nếu có)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            currentUser = (User) authentication.getPrincipal();
        }

        // 2. Tạo mới Invoice (chưa set total)
        Invoice invoice = Invoice.builder()
                .invoiceDate(LocalDateTime.now())
                .total(0.0)
                .user(currentUser)
                .build();
        invoice = invoiceRepository.save(invoice);

        // 3. Tạo danh sách ItemInvoice từ các Item trong giỏ
        List<ItemInvoice> itemInvoices = new ArrayList<>();
        for (Item item : cart.getItemList()) {
            Book book = item.getBook();
            if (book == null || book.getPrice() == null) continue;

            ItemInvoice itemInvoice = ItemInvoice.builder()
                    .invoice(invoice)
                    .book(book)
                    .quantity(item.getQuantity())
                    .unitPrice(book.getPrice())
                    .build();
            itemInvoices.add(itemInvoice);
        }

        if (itemInvoices.isEmpty()) {
            return null;
        }

        // 4. Lưu các ItemInvoice
        itemInvoiceRepository.saveAll(itemInvoices);

        // 5. Cập nhật lại total và danh sách itemInvoices cho Invoice, rồi lưu lại
        invoice.setItemInvoices(itemInvoices);
        invoice.setTotal(invoice.calcTotal());
        invoice = invoiceRepository.save(invoice);

        // 6. Lưu ý: Quan hệ User-Invoice được quản lý thông qua Invoice.user (đã set ở bước 2)
        // Không cần lưu lại User vì Invoice đã có reference đến User

        // 7. Xóa giỏ hàng khỏi session
        clearCart(session);

        return invoice;
    }
}

