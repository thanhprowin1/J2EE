// Simple client-side handler for updating quantities in the cart.
// Expect an <input> with class 'cart-qty' and data-id = book id.

document.addEventListener('DOMContentLoaded', function () {
    const qtyInputs = document.querySelectorAll('.cart-qty');
    qtyInputs.forEach(function (input) {
        input.addEventListener('change', function () {
            const bookId = this.getAttribute('data-id');
            const qty = parseInt(this.value, 10);
            if (!bookId || isNaN(qty) || qty <= 0) {
                return;
            }
            // Gọi endpoint cập nhật số lượng theo yêu cầu: /cart/updateCart/{id}/{quantity}
            window.location.href = `/cart/updateCart/${bookId}/${qty}`;
        });
    });
});

