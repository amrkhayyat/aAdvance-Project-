package model;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("90.00");
    private static final BigDecimal ONE_TIME_CHARGE = new BigDecimal("0.00");

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal nightlyRate() {
        return NIGHTLY_RATE;
    }

    @Override
    public BigDecimal oneTimeCharge() {
        return ONE_TIME_CHARGE;
    }
}
