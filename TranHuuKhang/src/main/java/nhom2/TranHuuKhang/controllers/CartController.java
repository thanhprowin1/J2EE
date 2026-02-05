package nhom2.TranHuuKhang.controllers;

import nhom2.TranHuuKhang.daos.Cart;
import nhom2.TranHuuKhang.services.BookService;
import nhom2.TranHuuKhang.services.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BookService bookService;

    /**
     * Hiển thị giỏ hàng: /cart (GET)
     */
    @GetMapping
    public String showCart(HttpSession session, Model model) {
        Cart cart = cartService.getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("items", cart.getItemList());
        model.addAttribute("totalPrice", cart.getTotalAmount());
        model.addAttribute("totalQuantity", cart.getTotalQuantity());
        model.addAttribute("totalAmount", cart.getTotalAmount());
        return "book/cart";
    }

    /**
     * Xoá 1 sản phẩm khỏi giỏ: /cart/removeFromCart/{id} (GET)
     */
    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(@PathVariable("id") String id, HttpSession session) {
        cartService.removeBookFromCart(session, id);
        return "redirect:/cart";
    }

    /**
     * Cập nhật số lượng: /cart/updateCart/{id}/{quantity} (GET)
     */
    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(@PathVariable("id") String id,
                             @PathVariable("quantity") int quantity,
                             HttpSession session,
                             Model model) {
        Cart cart = cartService.getCart(session);
        if (quantity <= 0) {
            cart.removeItem(id);
        } else {
            cart.getItemList().stream()
                    .filter(item -> item.getBook().getId().equals(id))
                    .findFirst()
                    .ifPresent(item -> item.setQuantity(quantity));
        }
        cartService.updateCart(session, cart);

        model.addAttribute("cart", cart);
        model.addAttribute("items", cart.getItemList());
        model.addAttribute("totalPrice", cart.getTotalAmount());
        model.addAttribute("totalQuantity", cart.getTotalQuantity());
        model.addAttribute("totalAmount", cart.getTotalAmount());
        return "book/cart";
    }

    /**
     * Xoá toàn bộ giỏ: /cart/clearCart (GET)
     */
    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/cart";
    }

    /**
     * Thanh toán giỏ hàng: /cart/checkout (GET)
     * Lưu giỏ hàng hiện tại thành hoá đơn trong CSDL và xoá giỏ trong session.
     */
    @GetMapping("/checkout")
    public String checkout(HttpSession session) {
        cartService.checkout(session);
        return "redirect:/books";
    }
}

