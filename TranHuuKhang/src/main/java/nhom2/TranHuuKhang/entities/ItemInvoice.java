package nhom2.TranHuuKhang.entities;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "item_invoice")
public class ItemInvoice {

    @Id
    private String id;

    /**
     * Số lượng sách trong dòng hoá đơn.
     */
    @NotNull
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    /**
     * Đơn giá tại thời điểm lập hoá đơn.
     */
    @NotNull
    private Double unitPrice;

    /**
     * Sách tương ứng với dòng hoá đơn.
     */
    @DBRef
    @ToString.Exclude
    private Book book;

    /**
     * Hoá đơn mà dòng này thuộc về.
     */
    @DBRef
    @ToString.Exclude
    private Invoice invoice;

    /**
     * Thành tiền = unitPrice * quantity.
     */
    public Double getAmount() {
        if (unitPrice == null || quantity == null) return 0.0;
        return unitPrice * quantity;
    }
}

