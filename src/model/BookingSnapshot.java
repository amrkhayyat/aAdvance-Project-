package model;

import state.BookingState;

public record BookingSnapshot(int bookingId, BookingState state) {
}
