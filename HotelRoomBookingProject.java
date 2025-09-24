
import java.io.*;
import java.time.LocalDate;
import java.util.*;

abstract class Room implements Serializable {
    private int roomNumber;
    private String roomType;
    private boolean isBooked;
    private String customerName;
    private String contactNumber;
    private LocalDate checkInDate;

    public Room(int roomNumber, String roomType) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.isBooked = false;
    }

    // Encapsulation - Getters & Setters
    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }
    public String getCustomerName() { return customerName; }
    public String getContactNumber() { return contactNumber; }
    public void setCustomerDetails(String name, String contact) {
        this.customerName = name;
        this.contactNumber = contact;
        this.checkInDate = LocalDate.now();
    }
    public LocalDate getCheckInDate() { return checkInDate; }

    // Abstraction
    public abstract void bookRoom(String name, String contact);
    public abstract double getPrice();

    public void checkOut(int nights) {
        if (!isBooked) {
            System.out.println("Room " + roomNumber + " is already vacant.");
        } else {
            double bill = getPrice() * nights;
            System.out.println("Customer: " + customerName);
            System.out.println("Contact: " + contactNumber);
            System.out.println("Check-in Date: " + checkInDate);
            System.out.println("Check-out Date: " + LocalDate.now());
            System.out.println("Total Bill for " + nights + " nights: ₹" + bill);
            logHistory("Checked out: Room " + roomNumber + " | Customer: " + customerName + " | ₹" + bill);
            customerName = null;
            contactNumber = null;
            checkInDate = null;
            isBooked = false;
        }
    }

    public void logHistory(String text) {
        try (FileWriter fw = new FileWriter("booking_history.txt", true)) {
            fw.write(LocalDate.now() + " - " + text + "\n");
        } catch (IOException e) {
            System.out.println("Error writing to history file.");
        }
    }
}

// Inheritance + Polymorphism
class StandardRoom extends Room {
    public StandardRoom(int roomNumber) {
        super(roomNumber, "Standard");
    }

    @Override
    public void bookRoom(String name, String contact) {
        if (isBooked()) {
            System.out.println("Room " + getRoomNumber() + " is already booked.");
        } else {
            setBooked(true);
            setCustomerDetails(name, contact);
            System.out.println("Standard Room " + getRoomNumber() + " booked successfully. Price: ₹" + getPrice());
            logHistory("Booked: Room " + getRoomNumber() + " (Standard) by " + name);
        }
    }

    @Override
    public double getPrice() {
        return 2000.0;
    }
}

class DeluxeRoom extends Room {
    public DeluxeRoom(int roomNumber) {
        super(roomNumber, "Deluxe");
    }

    @Override
    public void bookRoom(String name, String contact) {
        if (isBooked()) {
            System.out.println("Room " + getRoomNumber() + " is already booked.");
        } else {
            setBooked(true);
            setCustomerDetails(name, contact);
            System.out.println("Deluxe Room " + getRoomNumber() + " booked successfully. Price: ₹" + getPrice());
            logHistory("Booked: Room " + getRoomNumber() + " (Deluxe) by " + name);
        }
    }

    @Override
    public double getPrice() {
        return 3500.0;
    }
}

class SuiteRoom extends Room {
    public SuiteRoom(int roomNumber) {
        super(roomNumber, "Suite");
    }

    @Override
    public void bookRoom(String name, String contact) {
        if (isBooked()) {
            System.out.println("Room " + getRoomNumber() + " is already booked.");
        } else {
            setBooked(true);
            setCustomerDetails(name, contact);
            System.out.println("Suite Room " + getRoomNumber() + " booked successfully. Price: ₹" + getPrice());
            logHistory("Booked: Room " + getRoomNumber() + " (Suite) by " + name);
        }
    }

    @Override
    public double getPrice() {
        return 5000.0;
    }
}

public class HotelRoomBookingProject {
    static List<Room> rooms = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        adminLogin();
        loadRooms();
        menu();
        saveRooms();
        System.out.println("Exiting program. Thank you!");
    }

    public static void adminLogin() {
        System.out.println("===== Hotel Room Booking System =====");
        System.out.print("Enter Admin Username: ");
        String user = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();
        if (!(user.equals("admin") && pass.equals("1234"))) {
            System.out.println("Invalid login. Exiting.");
            System.exit(0);
        }
    }

    public static void loadRooms() {
        // Hardcoded rooms
        rooms.add(new StandardRoom(101));
        rooms.add(new StandardRoom(102));
        rooms.add(new DeluxeRoom(201));
        rooms.add(new DeluxeRoom(202));
        rooms.add(new SuiteRoom(301));
    }

    public static void saveRooms() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("rooms.ser"))) {
            out.writeObject(rooms);
        } catch (IOException e) {
            System.out.println("Could not save rooms.");
        }
    }

    public static void menu() {
        int choice;
        do {
            System.out.println("\n1. View Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Check Out");
            System.out.println("4. Search by Type");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1: viewRooms(); break;
                case 2: bookRoom(); break;
                case 3: checkOut(); break;
                case 4: searchByType(); break;
                case 5: break;
                default: System.out.println("Invalid option.");
            }
        } while (choice != 5);
    }

    public static void viewRooms() {
        System.out.printf("\n%-6s %-10s %-10s %-20s\n", "No.", "Type", "Status", "Customer");
        for (Room room : rooms) {
            String status = room.isBooked() ? "Booked" : "Available";
            String customer = room.isBooked() ? room.getCustomerName() : "-";
            System.out.printf("%-6d %-10s %-10s %-20s\n",
                    room.getRoomNumber(), room.getRoomType(), status, customer);
        }
    }

    public static void bookRoom() {
        System.out.print("Enter room number to book: ");
        int roomNo = sc.nextInt();
        sc.nextLine();
        Room room = findRoom(roomNo);
        if (room == null) {
            System.out.println("Room not found.");
            return;
        }
        if (room.isBooked()) {
            System.out.println("Room already booked.");
            return;
        }
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();
        System.out.print("Enter contact number: ");
        String contact = sc.nextLine();
        room.bookRoom(name, contact);
    }
public static void checkOut() {
    System.out.print("Enter room number to check out: ");
    int roomNo = sc.nextInt();
    sc.nextLine(); // consume newline
    Room room = findRoom(roomNo);
    if (room == null) {
        System.out.println("Room not found.");
        return;
    }
    if (!room.isBooked()) {
        System.out.println("Room is already vacant.");
        return;
    }
    System.out.print("Enter number of nights stayed: ");
    int nights = sc.nextInt();
    sc.nextLine(); // consume newline
    room.checkOut(nights);
}
    /*public static void checkOut() {
        System.out.print("Enter room number to check out: ");
        int roomNo = sc.nextInt();
        Room room = findRoom(roomNo);
        if (room == null) {
            System.out.println("Room not found.");
            return;
        }
        if (!room.isBooked()) {
            System.out.println("Room is already vacant.");
            return;
        }
        System.out.print("Enter number of nights stayed: ");
        int nights = sc.nextInt();
        room.checkOut(nights);
    }*/

    public static void searchByType() {
        System.out.print("Enter room type (Standard/Deluxe/Suite): ");
        String type = sc.nextLine();
        System.out.println("Matching Rooms:");
        for (Room room : rooms) {
            if (room.getRoomType().equalsIgnoreCase(type)) {
                String status = room.isBooked() ? "Booked" : "Available";
                System.out.printf("Room %d - %s\n", room.getRoomNumber(), status);
            }
        }
    }

    public static Room findRoom(int number) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == number)
                return room;
        }
        return null;
    }
}



