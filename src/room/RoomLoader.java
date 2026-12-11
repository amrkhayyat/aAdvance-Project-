package room;

import error.RoomFileException;
import model.Room;
import model.RoomStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RoomLoader {
    private final Map<String, RoomCreator> creators;

    public RoomLoader(Map<String, RoomCreator> creators) {
        this.creators = Map.copyOf(creators);
    }

    public List<Room> load(Path file) {
        List<Room> rooms = new ArrayList<>();
        Set<Integer> roomNumbers = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            int lineNumber = 0;
            String line = reader.readLine();

            while (line != null) {
                lineNumber++;
                String row = line.trim();
                if (!row.isEmpty() && !row.startsWith("#")) {
                    Room room = parseRoom(file, lineNumber, row);
                    if (!roomNumbers.add(room.getNumber())) {
                        throw new RoomFileException(file + ":" + lineNumber
                            + ": duplicate room " + room.getNumber() + ".");
                    }
                    rooms.add(room);
                }
                line = reader.readLine();
            }
        } catch (IOException exception) {
            throw new RoomFileException("Could not read room configuration: " + file, exception);
        }

        return List.copyOf(rooms);
    }

    private Room parseRoom(Path file, int lineNumber, String row) {
        String source = file + ":" + lineNumber + ": ";
        String[] fields = row.split(";", -1);
        if (fields.length < 2 || fields.length > 3) {
            throw new RoomFileException(source + "expected TYPE;NUMBER[;STATUS].");
        }

        String type = fields[0].trim();
        RoomCreator creator = creators.get(type);
        if (creator == null) {
            throw new RoomFileException(source + "unknown room type '" + type + "'.");
        }

        try {
            int number = Integer.parseInt(fields[1].trim());
            RoomStatus status = RoomStatus.AVAILABLE;
            if (fields.length == 3) {
                status = RoomStatus.valueOf(fields[2].trim());
            }
            return creator.create(number, status);
        } catch (IllegalArgumentException exception) {
            throw new RoomFileException(source + "invalid room number or status.", exception);
        }
    }
}
