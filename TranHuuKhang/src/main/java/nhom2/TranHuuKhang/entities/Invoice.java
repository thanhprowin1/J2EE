package nhom2.TranHuuKhang.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "invoices")
public class Invoice {

    @Id
    private String id;

    /**
     * Thời điểm lập hoá đơn.
     */
    private LocalDateTime invoiceDate;

    /**
     * Tổng tiền hoá đơn.
     */
    private Double total;

    /**
     * Người dùng sở hữu hoá đơn này.
     */
    @DBRef
    @ToString.Exclude
    private User user;

    /**
     * Danh sách các dòng chi tiết hoá đơn.
     */
    @DBRef(lazy = true)
    @ToString.Exclude
    @Builder.Default
    private List<ItemInvoice> itemInvoices = new ArrayList<>();

    public Double calcTotal() {
        return itemInvoices.stream()
                .mapToDouble(ItemInvoice::getAmount)
                .sum();
    }
}

