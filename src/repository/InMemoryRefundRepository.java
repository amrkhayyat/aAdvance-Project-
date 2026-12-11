package repository;

import model.RefundRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class InMemoryRefundRepository implements RefundRepository {
    private final List<RefundRecord> refunds = new ArrayList<>();

    @Override
    public void save(RefundRecord refund) {
        refunds.add(refund);
    }

    @Override
    public List<RefundRecord> findAll() {
        return List.copyOf(refunds);
    }

    @Override
    public Optional<RefundRecord> findByBookingId(int id) {
        return refunds.stream().filter(refund -> refund.bookingId() == id).findFirst();
    }
}
