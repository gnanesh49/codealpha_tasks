import java.io.*;
import java.util.*;

// Room class
class Room {
    private int roomNumber;
    private String category;
    private boolean isBooked;

    public Room(int roomNumber, String category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.isBooked = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    public String toString() {
        return "Room " + roomNumber + " [" + category + "] - " + (isBooked ? "Booked" : "Available");
    }
}

// Reservation class
class Reservation {
    private String guestName;
    private int roomNumber;
    private String category;

    public Reservation(String guestName, int roomNumber, String category) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.category = category;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public String toString() {
        return "Reservation for " + guestName + " | Room: " + roomNumber + " (" + category + ")";
    }

    public String toFileFormat() {
        return guestName + "," + roomNumber + "," + category;
    }

    public static Reservation fromFileFormat(String line) {
        String[] parts = line.split(",");
        return new Reservation(parts[0], Integer.parseInt(parts[1]), parts[2]);
    }
}

// Hotel class
class Hotel {
    private List<Room> rooms;
    private List<Reservation> reservations;

    public Hotel() {
        rooms = new ArrayList<>();
        reservations = new ArrayList<>();
        initializeRooms();
        loadReservations();
    }

    private void initializeRooms() {
        for (int i = 1; i <= 5; i++) {
            rooms.add(new Room(i, "Standard"));
        }
        for (int i = 6; i <= 8; i++) {
            rooms.add(new Room(i, "Deluxe"));
        }
        for (int i = 9; i <= 10; i++) {
            rooms.add(new Room(i, "Suite"));
        }
    }

    public void showAvailableRooms() {
        System.out.println("Available Rooms:");
        for (Room room : rooms) {
            if (!room.isBooked()) {
                System.out.println(room);
            }
        }
    }

    public void showAllRooms() {
        System.out.println("All Rooms:");
        for (Room room : rooms) {
            System.out.println(room);
        }
    }

    public boolean bookRoom(String category, String guestName) {
        for (Room room : rooms) {
            if (room.getCategory().equalsIgnoreCase(category) && !room.isBooked()) {
                room.setBooked(true);
                Reservation reservation = new Reservation(guestName, room.getRoomNumber(), category);
                reservations.add(reservation);
                saveReservations();
                simulatePayment();
                System.out.println("Booking successful!\n" + reservation);
                return true;
            }
        }
        System.out.println("No available rooms in category: " + category);
        return false;
    }

    public boolean cancelReservation(String guestName) {
        Iterator<Reservation> iterator = reservations.iterator();
        boolean found = false;

        while (iterator.hasNext()) {
            Reservation r = iterator.next();
            if (r.getGuestName().equalsIgnoreCase(guestName)) {
                iterator.remove();
                Room room = findRoomByNumber(r.getRoomNumber());
                if (room != null) {
                    room.setBooked(false);
                }
                saveReservations();
                System.out.println("Reservation cancelled for: " + guestName);
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("No reservation found for: " + guestName);
        }

        return found;
    }

    public void viewBookingDetails(String guestName) {
        for (Reservation r : reservations) {
            if (r.getGuestName().equalsIgnoreCase(guestName)) {
                System.out.println("Booking Found:\n" + r);
                return;
            }
        }
        System.out.println("No booking found for: " + guestName);
    }

    private Room findRoomByNumber(int number) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == number) {
                return room;
            }
        }
        return null;
    }

    private void simulatePayment() {
        System.out.println("Processing payment...");
        try {
            Thread.sleep(1000); // simulate delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Payment successful!");
    }

    private void saveReservations() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("reservations.txt"))) {
            for (Reservation r : reservations) {
                writer.write(r.toFileFormat());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations.");
        }
    }

    private void loadReservations() {
        File file = new File("reservations.txt");
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Reservation res = Reservation.fromFileFormat(line);
                reservations.add(res);
                Room room = findRoomByNumber(res.getRoomNumber());
                if (room != null) {
                    room.setBooked(true);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations.");
        }
    }
}

// Main Class (Entry Point)
public class HotelReservationSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Hotel hotel = new Hotel();

        while (true) {
            System.out.println("\n--- HOTEL RESERVATION SYSTEM ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. View Available Rooms");
            System.out.println("3. Book a Room");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. View My Booking");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int option = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (option) {
                case 1 -> hotel.showAllRooms();
                case 2 -> hotel.showAvailableRooms();
                case 3 -> {
                    System.out.print("Enter your name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter room category (Standard/Deluxe/Suite): ");
                    String category = scanner.nextLine();
                    hotel.bookRoom(category, name);
                }
                case 4 -> {
                    System.out.print("Enter your name to cancel reservation: ");
                    String name = scanner.nextLine();
                    hotel.cancelReservation(name);
                }
                case 5 -> {
                    System.out.print("Enter your name to view booking: ");
                    String name = scanner.nextLine();
                    hotel.viewBookingDetails(name);
                }
                case 6 -> {
                    System.out.println("Thank you for using the Hotel Reservation System!");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }
}
