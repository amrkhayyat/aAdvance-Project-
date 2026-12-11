package room;

import model.SuiteRoom;
import model.Room;
import model.RoomStatus;

public final class SuiteRoomCreator extends RoomCreator {
    @Override
    protected Room makeRoom(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
