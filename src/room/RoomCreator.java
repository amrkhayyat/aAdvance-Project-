package room;

import model.Room;
import model.RoomStatus;

public abstract class RoomCreator {
    public final Room create(int number, RoomStatus status) {
        return makeRoom(number, status);
    }

    protected abstract Room makeRoom(int number, RoomStatus status);
}
