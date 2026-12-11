package repository;

import model.RefundRecord;

import java.util.List;
import java.util.Optional;

public interface RefundRepository {
    void save(RefundRecord refund);
    List<RefundRecord> findAll();
    Optional<RefundRecord> findByBookingId(int id);
}
