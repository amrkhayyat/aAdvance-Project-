package room;

import model.SingleRoom;
import model.Room;
import model.RoomStatus;

public final class SingleRoomCreator extends RoomCreator {
    @Override
    protected Room makeRoom(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
