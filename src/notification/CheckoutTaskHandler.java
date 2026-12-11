package notification;

import model.Room;

public interface CheckoutTaskHandler {
    void addForCheckout(int bookingId, Room room);
}
