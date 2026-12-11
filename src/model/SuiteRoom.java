package model;

import java.math.BigDecimal;

public final class SuiteRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("180.00");
    private static final BigDecimal ONE_TIME_CHARGE = new BigDecimal("25.00");

    public SuiteRoom(int number, RoomStatus status) {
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
