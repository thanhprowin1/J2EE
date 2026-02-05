package nhom2.TranHuuKhang.repositories;

import nhom2.TranHuuKhang.entities.Invoice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IInvoiceRepository extends MongoRepository<Invoice, String> {
}

