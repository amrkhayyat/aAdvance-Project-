
package service;

import error.BookingNotFoundException;
import error.InvalidStateTransitionException;
import error.RoomNotAvailableException;
import error.RoomNotFoundException;
import error.RoomNotReadyException;
import error.UndoNotAllowedException;
import model.Booking;
import model.BookingBuilder;
import model.BookingSnapshot;
import model.DateRange;
import model.Money;
import model.PaymentReceipt;
import model.RefundRecord;
import model.Room;
import model.RoomStatus;
import notification.BookingEvent;
import notification.BookingEventPublisher;
import notification.BookingEventType;
import payment.PaymentService;
import pricing.PricingService;
import refund.RefundService;
import repository.BookingRepository;
import repository.RefundRepository;
import repository.RoomRepository;
import state.BookingState;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class BookingService implements command.BookingCommandGateway {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PaymentService payments;
    private final RefundService refundService;
    private final RefundRepository refunds;
    private final BookingEventPublisher events;
    private final Clock clock;
    private final HousekeepingService housekeeping;
    private final java.util.Map<String, BookingSnapshot> commandSnapshots = new java.util.concurrent.ConcurrentHashMap<>();

    public BookingService(
            BookingRepository bookings,
            RoomRepository rooms,
            PricingService pricing,
            PaymentService payments,
            RefundService refundService,
            RefundRepository refunds,
            BookingEventPublisher events,
            Clock clock,
            HousekeepingService housekeeping) {

        this.bookings = bookings;
        this.rooms = rooms;
        this.pricing = pricing;
        this.payments = payments;
        this.refundService = refundService;
        this.refunds = refunds;
        this.events = events;
        this.clock = clock;
        this.housekeeping = housekeeping;
    }


    // All booking creation enters the domain through BookingBuilder.
    // The command layer receives the created Booking so it can undo it safely.
    @Override
    public Booking createBooking(BookingBuilder builder) {
        return create(builder);
    }

    @Override
    public void undoCreateBooking(String bookingId) {
        removeCreated(Integer.parseInt(bookingId));
    }

    @Override
    public void recreateBooking(Booking booking) {
        recreate(booking);
    }

    @Override
    public void checkIn(String bookingId) {
        int id = Integer.parseInt(bookingId);
        commandSnapshots.put("CHECKIN:" + bookingId, snapshot(id));
        checkIn(id);
    }

    @Override
    public void undoCheckIn(String bookingId) {
        int id = Integer.parseInt(bookingId);
        BookingSnapshot before = commandSnapshots.remove("CHECKIN:" + bookingId);
        if (before == null) throw new UndoNotAllowedException("No check-in snapshot is available.");
        undoCheckIn(before, snapshot(id));
    }

    @Override
    public void checkOut(String bookingId) {
        int id = Integer.parseInt(bookingId);
        commandSnapshots.put("CHECKOUT:" + bookingId, snapshot(id));
        checkOut(id);
    }

    @Override
    public void undoCheckOut(String bookingId) {
        int id = Integer.parseInt(bookingId);
        BookingSnapshot before = commandSnapshots.remove("CHECKOUT:" + bookingId);
        if (before == null) throw new UndoNotAllowedException("No check-out snapshot is available.");
        undoCheckOut(before, snapshot(id));
    }

    @Override
    public void cancelBooking(String bookingId) {
        int id = Integer.parseInt(bookingId);
        commandSnapshots.put("CANCEL:" + bookingId, snapshot(id));
        cancel(id);
    }

    @Override
    public void undoCancelBooking(String bookingId) {
        int id = Integer.parseInt(bookingId);
        BookingSnapshot before = commandSnapshots.remove("CANCEL:" + bookingId);
        if (before == null) throw new UndoNotAllowedException("No cancellation snapshot is available.");
        undoCancellation(before, snapshot(id));
    }

    @Override
    public boolean isRefundIssued(String bookingId) {
        return refunds.findByBookingId(Integer.parseInt(bookingId)).isPresent();
    }

    public Booking create(BookingBuilder builder) {

        DateRange dates = builder.validate();

        Room room = findRoom(builder.getRoom().getNumber());

        checkAvailability(room, dates, 0);

        Money total = pricing.quote(
                builder.getGuest(),
                room,
                dates,
                builder.getExtras()
        );

        Booking booking = builder
                .room(room)
                .build(bookings.nextId(), total);

        bookings.save(booking);

        publish(booking, BookingEventType.CREATED);

        return booking;
    }

    public void pay(int id) {

        Booking booking = find(id);

        BookingState next = booking.getState().pay();

        PaymentReceipt receipt = payments.charge(booking);

        booking.recordPayment(receipt);

        apply(booking, next, BookingEventType.CONFIRMED);
    }

    public void checkIn(int id) {

        Booking booking = find(id);

        BookingState next = booking.getState().checkIn();

        if (!LocalDate.now(clock).equals(
                booking.getDates().checkIn())) {

            throw new InvalidStateTransitionException(
                    "Check-in is allowed only on the arrival date."
            );
        }

        if (!booking.getRoom().isReadyForCheckIn()) {

            throw new RoomNotReadyException(
                    "Room " + booking.getRoom().getNumber()
                            + " is " + booking.getRoom().getStatus()
                            + " and is not ready for check-in."
            );
        }

        booking.getRoom().occupy();

        apply(booking, next, BookingEventType.CHECKED_IN);
    }

    public void checkOut(int id) {

        Booking booking = find(id);

        BookingState next = booking.getState().checkOut();

        booking.getRoom().markDirty();

        apply(booking, next, BookingEventType.CHECKED_OUT);
    }

    public void cancel(int id) {

        Booking booking = find(id);

        BookingState next = booking.getState().cancel();

        LocalDate today = LocalDate.now(clock);

        Optional<PaymentReceipt> receipt = booking.payment();

        if (receipt.isPresent()) {

            Money refund = refundService.calculateRefund(booking, receipt.get().total());

            if (refund.getAmount().signum() > 0) {

                payments.refund(receipt.get(), refund);

                refunds.save(
                        new RefundRecord(id, refund, today)
                );
            }
        }

        apply(booking, next, BookingEventType.CANCELLED);
    }

    public void markNoShow(int id) {

        Booking booking = find(id);

        BookingState next = booking.getState().markNoShow();

        if (LocalDate.now(clock).isBefore(
                booking.getDates().checkIn())) {

            throw new InvalidStateTransitionException(
                    "Mark no-show on or after the arrival date."
            );
        }

        apply(booking, next, BookingEventType.NO_SHOW);
    }

    public BookingSnapshot snapshot(int id) {
        return find(id).snapshot();
    }

    public void undoCheckIn(
            BookingSnapshot before,
            BookingSnapshot after) {

        Booking booking = undoable(before, after);

        booking.getRoom().restoreAvailableAfterCheckIn();

        restore(booking, before);
    }

    public void undoCheckOut(
            BookingSnapshot before,
            BookingSnapshot after) {

        Booking booking = undoable(before, after);

        Room room = booking.getRoom();

        if (room.getStatus() != RoomStatus.DIRTY) {

            throw new UndoNotAllowedException(
                    "The room is no longer dirty."
            );
        }

        housekeeping.removeOpenTaskForBooking(booking.getId());

        room.restoreOccupiedAfterCheckout();

        restore(booking, before);
    }

    public void undoCancellation(
            BookingSnapshot before,
            BookingSnapshot after) {

        Booking booking = undoable(before, after);

        if (refunds.findByBookingId(
                booking.getId()).isPresent()) {

            throw new UndoNotAllowedException(
                    "A cancellation with a paid refund cannot be undone."
            );
        }

        checkAvailability(
                booking.getRoom(),
                booking.getDates(),
                booking.getId()
        );

        restore(booking, before);
    }

    public void removeCreated(int id) {

        Booking booking = find(id);

        if (!booking.getState().canRemoveUnpaidBooking()
                || booking.payment().isPresent()) {

            throw new UndoNotAllowedException(
                    "Only an unpaid pending booking can be removed."
            );
        }

        bookings.delete(id);

        publish(booking, BookingEventType.REMOVED);
    }

    public void recreate(Booking booking) {

        if (bookings.find(booking.getId()).isPresent()) {

            throw new UndoNotAllowedException(
                    "This booking already exists."
            );
        }

        checkAvailability(booking.getRoom(), booking.getDates(), 0);

        bookings.save(booking);

        publish(booking, BookingEventType.CREATED);
    }

    public Booking find(int id) {

        return bookings.find(id).orElseThrow(() ->
                new BookingNotFoundException(
                        "Booking " + id + " was not found."
                )
        );
    }

    public Room findRoom(int number) {

        return rooms.find(number).orElseThrow(() ->
                new RoomNotFoundException(
                        "Room " + number + " was not found."
                )
        );
    }

    public List<Booking> listBookings() {
        return bookings.findAll();
    }

    public List<Room> listRooms() {
        return rooms.findAll();
    }

    private void checkAvailability(
            Room room,
            DateRange dates,
            int ignoredId) {

        if (!room.allowsNewBooking()) {

            throw new RoomNotAvailableException(
                    "Room " + room.getNumber()
                            + " is under maintenance."
            );
        }

        for (Booking other : bookings.findAll()) {

            if (other.getId() != ignoredId
                    && other.getRoom().getNumber()
                    == room.getNumber()
                    && other.getState().occupiesDates()
                    && other.getDates().overlaps(dates)) {

                throw new RoomNotAvailableException(
                        "Room " + room.getNumber()
                                + " already has a booking during those dates."
                );
            }
        }
    }

    private Booking undoable(
            BookingSnapshot before,
            BookingSnapshot after) {

        Booking booking = find(before.bookingId());

        if (after.bookingId() != booking.getId()
                || after.state() != booking.getState()) {

            throw new UndoNotAllowedException(
                    "The booking changed after this action."
            );
        }

        return booking;
    }

    private void restore(
            Booking booking,
            BookingSnapshot before) {

        booking.restore(before);

        bookings.save(booking);

        publish(booking, BookingEventType.RESTORED);
    }

    private void apply(
            Booking booking,
            BookingState next,
            BookingEventType type) {

        booking.transitionTo(next);

        bookings.save(booking);

        publish(booking, type);
    }

    private void publish(
            Booking booking,
            BookingEventType type) {

        events.publish(
                new BookingEvent(
                        booking.getId(),
                        booking.getGuest(),
                        booking.getRoom(),
                        type,
                        clock.instant()
                )
        );
    }
}
