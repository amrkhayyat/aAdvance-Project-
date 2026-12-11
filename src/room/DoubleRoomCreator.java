package room;

import model.DoubleRoom;
import model.Room;
import model.RoomStatus;

public final class DoubleRoomCreator extends RoomCreator {
    @Override
    protected Room makeRoom(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
