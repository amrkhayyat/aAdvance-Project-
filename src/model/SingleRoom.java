package model;

import java.math.BigDecimal;

public final class SingleRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("50.00");
    private static final BigDecimal ONE_TIME_CHARGE = new BigDecimal("0.00");

    public SingleRoom(int number, RoomStatus status) {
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
