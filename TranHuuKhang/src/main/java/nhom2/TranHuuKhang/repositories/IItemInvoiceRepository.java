package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.ItemInvoice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IItemInvoiceRepository extends MongoRepository<ItemInvoice, String> {
}

