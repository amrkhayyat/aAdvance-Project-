package ui;

import command.CommandHistory;
import model.DoubleRoom;
import model.RoomStatus;
import model.SingleRoom;
import model.SuiteRoom;
import notification.AuditListener;
import notification.BookingEventPublisher;
import notification.BookingEventType;
import notification.ConsoleEmailSender;
import notification.ConsoleSmsSender;
import notification.EmailListener;
import notification.InMemoryAuditLog;
import notification.SmsListener;
import notification.HousekeepingListener;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import payment.PaymentService;
import pricing.AirportPickupDecorator;
import pricing.BasePriceCalculator;
import pricing.ExtraBedDecorator;
import pricing.LateCheckoutDecorator;
import pricing.PricingStrategy;
import pricing.PricingService;
import pricing.RamadanPricingStrategy;
import pricing.StandardPricingStrategy;
import refund.GoldRefundStrategy;
import refund.RefundService;
import refund.StandardRefundStrategy;
import repository.InMemoryBookingRepository;
import repository.InMemoryRefundRepository;
import repository.InMemoryRoomRepository;
import repository.InMemoryTaskRepository;
import room.DoubleRoomCreator;
import room.SingleRoomCreator;
import room.SuiteRoomCreator;
import housekeeping.HousekeepingStaff;
import service.BookingService;
import service.HousekeepingService;
import service.ReportService;
import service.TextReportExporter;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.UnaryOperator;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (args.length > 0 && "--acceptance".equalsIgnoreCase(args[0])) {
            new AcceptanceScenarioRunner(Main::createSession, System.out).runAll();
            return;
        }
        Session session = createSession(LocalDate.now());
        ConsoleMenu menu = new ConsoleMenu(
                session.bookings(), session.housekeeping(),
                new ReportService(session.bookingRepository(), session.roomRepository(), session.refunds()),
                new TextReportExporter(), session.pricing(), session.payments(), session.history(),
                new AcceptanceScenarioRunner(Main::createSession, System.out), session.policies(),
                session.audit()::entries, new Scanner(System.in), System.out);
        menu.run();
    }

    public static Session createSession(LocalDate today) {
        Clock clock = Clock.fixed(today.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        InMemoryBookingRepository bookingRepository = new InMemoryBookingRepository();
        InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
        InMemoryRefundRepository refundRepository = new InMemoryRefundRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();

        // Factory Method keeps room construction behind creator abstractions.
        roomRepository.save(new SingleRoomCreator().create(101, RoomStatus.AVAILABLE));
        roomRepository.save(new DoubleRoomCreator().create(201, RoomStatus.AVAILABLE));
        SuiteRoomCreator suiteCreator = new SuiteRoomCreator();
        roomRepository.save(suiteCreator.create(301, RoomStatus.AVAILABLE));
        roomRepository.save(suiteCreator.create(302, RoomStatus.MAINTENANCE));

        HousekeepingService housekeeping = new HousekeepingService(taskRepository, roomRepository);
        housekeeping.addStaff(new HousekeepingStaff("HK-01", "Housekeeping Staff 1"));
        housekeeping.addStaff(new HousekeepingStaff("HK-02", "Housekeeping Staff 2"));
        BookingEventPublisher publisher = new BookingEventPublisher();
        InMemoryAuditLog audit = new InMemoryAuditLog();
        MessageLog messages = new MessageLog();
        PrintStream messageOutput = new PrintStream(messages, true, java.nio.charset.StandardCharsets.UTF_8);
        EmailListener emailListener = new EmailListener(new ConsoleEmailSender(messageOutput));
        SmsListener smsListener = new SmsListener(new ConsoleSmsSender(messageOutput));
        AuditListener auditListener = new AuditListener(audit);
        for (BookingEventType type : BookingEventType.values()) {
            publisher.subscribe(type, emailListener);
            publisher.subscribe(type, smsListener);
            publisher.subscribe(type, auditListener);
        }
        publisher.subscribe(BookingEventType.CHECKED_OUT, new HousekeepingListener(housekeeping));

        PayFastAdapter payFast = new PayFastAdapter(new PayFastClient(), "HOTELHUB-MERCHANT");
        GlobalPayAdapter globalPay = new GlobalPayAdapter(new GlobalPayGateway(), "HOTELHUB-API-TOKEN");
        PaymentService payments = new PaymentService(payFast);
        payments.registerProvider(payFast.providerKey(), payFast);
        payments.registerProvider(globalPay.providerKey(), globalPay);
        payments.selectProvider(payFast.providerKey());

        Map<String, PricingStrategy> policies = new LinkedHashMap<>();
        policies.put("STANDARD", new StandardPricingStrategy());
        policies.put("RAMADAN", new RamadanPricingStrategy());
        Map<model.BookingExtra, UnaryOperator<pricing.PriceCalculator>> extras = new LinkedHashMap<>();
        extras.put(model.BookingExtra.EXTRA_BED, ExtraBedDecorator::new);
        extras.put(model.BookingExtra.AIRPORT_PICKUP, AirportPickupDecorator::new);
        extras.put(model.BookingExtra.LATE_CHECKOUT, LateCheckoutDecorator::new);
        PricingService pricing = new PricingService(policies.get("STANDARD"), new BasePriceCalculator(), extras);

        RefundService refundService = new RefundService(new StandardRefundStrategy(clock), new GoldRefundStrategy());
        BookingService bookings = new BookingService(bookingRepository, roomRepository, pricing, payments,
                refundService, refundRepository, publisher, clock, housekeeping);
        CommandHistory history = new CommandHistory(audit::record);
        return new Session(bookings, pricing, policies, payments, refundRepository, housekeeping, history,
                audit, messages, bookingRepository, roomRepository);
    }

    public static final class Session {
        private final BookingService bookings;
        private final PricingService pricing;
        private final Map<String, PricingStrategy> policies;
        private final PaymentService payments;
        private final InMemoryRefundRepository refunds;
        private final HousekeepingService housekeeping;
        private final CommandHistory history;
        private final InMemoryAuditLog audit;
        private final MessageLog messages;
        private final InMemoryBookingRepository bookingRepository;
        private final InMemoryRoomRepository roomRepository;

        private Session(BookingService bookings, PricingService pricing, Map<String, PricingStrategy> policies,
                        PaymentService payments, InMemoryRefundRepository refunds, HousekeepingService housekeeping,
                        CommandHistory history, InMemoryAuditLog audit, MessageLog messages,
                        InMemoryBookingRepository bookingRepository, InMemoryRoomRepository roomRepository) {
            this.bookings = bookings; this.pricing = pricing; this.policies = Map.copyOf(policies);
            this.payments = payments; this.refunds = refunds; this.housekeeping = housekeeping;
            this.history = history; this.audit = audit; this.messages = messages;
            this.bookingRepository = bookingRepository; this.roomRepository = roomRepository;
        }
        public BookingService bookings() { return bookings; }
        public PricingService pricing() { return pricing; }
        public Map<String, PricingStrategy> policies() { return policies; }
        public PaymentService payments() { return payments; }
        public InMemoryRefundRepository refunds() { return refunds; }
        public HousekeepingService housekeeping() { return housekeeping; }
        public CommandHistory history() { return history; }
        public InMemoryAuditLog audit() { return audit; }
        public MessageLog messages() { return messages; }
        InMemoryBookingRepository bookingRepository() { return bookingRepository; }
        InMemoryRoomRepository roomRepository() { return roomRepository; }
    }

    public static final class MessageLog extends OutputStream {
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        @Override public synchronized void write(int value) { buffer.write(value); }
        @Override public synchronized void write(byte[] bytes, int offset, int length) throws IOException { buffer.write(bytes, offset, length); }
        public synchronized String get() { return buffer.toString(java.nio.charset.StandardCharsets.UTF_8); }
        public synchronized void clear() { buffer.reset(); }
    }
}
