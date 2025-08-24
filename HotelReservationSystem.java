import java.io.*;
import java.util.*;

class Room implements Serializable {
    private int roomNumber;
    private String type;
    private double price;
    private boolean available;

    public Room(int roomNumber, String type, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.available = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void setAvailable(boolean available) { this.available = available; }

    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - $" + price + " per night - " +
                (available ? "Available" : "Booked");
    }
}

class Reservation implements Serializable {
    private int reservationId;
    private String guestName;
    private Room room;
    private int nights;
    private double totalPrice;

    public Reservation(int id, String guestName, Room room, int nights) {
        this.reservationId = id;
        this.guestName = guestName;
        this.room = room;
        this.nights = nights;
        this.totalPrice = room.getPrice() * nights;
    }

    public int getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public Room getRoom() { return room; }
    public double getTotalPrice() { return totalPrice; }

    public String toString() {
        return "Reservation #" + reservationId + ": " + guestName +
                " booked Room " + room.getRoomNumber() + " (" + room.getType() + ") for " +
                nights + " nights. Total: $" + totalPrice;
    }
}

class Hotel implements Serializable {
    private List<Room> rooms = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private int nextReservationId = 1;

    public Hotel() {
        rooms.add(new Room(101, "Standard", 100));
        rooms.add(new Room(102, "Standard", 100));
        rooms.add(new Room(201, "Deluxe", 150));
        rooms.add(new Room(202, "Deluxe", 150));
        rooms.add(new Room(301, "Suite", 250));
    }

    public List<Room> searchRooms(String type) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getType().equalsIgnoreCase(type) && r.isAvailable()) {
                result.add(r);
            }
        }
        return result;
    }

    public Reservation bookRoom(String guestName, String type, int nights) {
        for (Room r : rooms) {
            if (r.getType().equalsIgnoreCase(type) && r.isAvailable()) {
                r.setAvailable(false);
                Reservation res = new Reservation(nextReservationId++, guestName, r, nights);
                reservations.add(res);
                return res;
            }
        }
        return null;
    }

    public boolean cancelReservation(int id) {
        for (Reservation res : reservations) {
            if (res.getReservationId() == id) {
                res.getRoom().setAvailable(true);
                reservations.remove(res);
                return true;
            }
        }
        return false;
    }

    public List<Reservation> getReservations() { return reservations; }
}

public class HotelReservationSystem {
    private static Hotel hotel = new Hotel();

    public static void main(String[] args) {
        loadHotel(); 
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== HOTEL RESERVATION SYSTEM ===");
            System.out.println("1. Search Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Reservations");
            System.out.println("5. Save & Exit");
            System.out.print("Choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1: searchRoomsFlow(sc); break;
                case 2: bookRoomFlow(sc); break;
                case 3: cancelFlow(sc); break;
                case 4: viewReservations(); break;
                case 5: saveHotel(); running = false; break;
                default: System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    private static void searchRoomsFlow(Scanner sc) {
        System.out.print("Enter room type (Standard/Deluxe/Suite): ");
        String type = sc.next();
        List<Room> available = hotel.searchRooms(type);
        if (available.isEmpty()) {
            System.out.println("No available " + type + " rooms.");
        } else {
            for (Room r : available) {
                System.out.println(r);
            }
        }
    }

    private static void bookRoomFlow(Scanner sc) {
        System.out.print("Enter guest name: ");
        String guest = sc.next();
        System.out.print("Enter room type (Standard/Deluxe/Suite): ");
        String type = sc.next();
        System.out.print("Enter number of nights: ");
        int nights = sc.nextInt();

        Reservation res = hotel.bookRoom(guest, type, nights);
        if (res != null) {
            System.out.println("Processing payment of $" + res.getTotalPrice() + "...");
            System.out.println("Booking confirmed!");
            System.out.println(res);
        } else {
            System.out.println("Booking failed. No available rooms of type " + type + ".");
        }
    }

    private static void cancelFlow(Scanner sc) {
        System.out.print("Enter reservation ID to cancel: ");
        int id = sc.nextInt();
        if (hotel.cancelReservation(id)) {
            System.out.println("Reservation cancelled.");
        } else {
            System.out.println("Reservation not found.");
        }
    }

    private static void viewReservations() {
        if (hotel.getReservations().isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation r : hotel.getReservations()) {
                System.out.println(r);
            }
        }
    }

    private static void saveHotel() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("hotel.dat"))) {
            out.writeObject(hotel);
            System.out.println("Data saved.");
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    private static void loadHotel() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("hotel.dat"))) {
            hotel = (Hotel) in.readObject();
            System.out.println("Data loaded.");
        } catch (Exception e) {
            System.out.println("No saved data found, starting fresh.");
        }
    }
}
