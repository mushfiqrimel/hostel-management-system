package hostelmanage;

public class Room {

    private String roomNumber;

    public Room(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }
        this.roomNumber = roomNumber.trim();
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    @Override
    public String toString() {
        return roomNumber;
    }
}