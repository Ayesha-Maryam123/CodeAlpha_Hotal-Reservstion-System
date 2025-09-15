import java.io.*;
import java.util.*;

class Reservation {
    int id;
    String customerName;
    String roomType;
    int days;

    Reservation(int id, String customerName, String roomType, int days) {
        this.id = id;
        this.customerName = customerName;
        this.roomType = roomType;
        this.days = days;
    }

    @Override
    public String toString() {
        return id + "," + customerName + "," + roomType + "," + days;
    }

    public static Reservation fromString(String line) {
        String[] parts = line.split(",");
        return new Reservation(Integer.parseInt(parts[0]), parts[1], parts[2], Integer.parseInt(parts[3]));
    }
}

public class HotelReservationSystem {
    private static final String FILE_NAME = "bookings.txt";
    private static List<Reservation> reservations = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) {
        loadReservations();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Hotel Reservation System ===");
            System.out.println("1. Book Room");
            System.out.println("2. View Reservations");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. Exit");
            System.out.print("Choose option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> bookRoom(sc);
                case 2 -> viewReservations();
                case 3 -> cancelReservation(sc);
                case 4 -> {
                    saveReservations();
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void bookRoom(Scanner sc) {
        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.println("Choose Room Type: 1. Standard  2. Deluxe  3. Suite");
        int roomChoice = sc.nextInt();
        sc.nextLine();

        String roomType;
        switch (roomChoice) {
            case 1 -> roomType = "Standard";
            case 2 -> roomType = "Deluxe";
            case 3 -> roomType = "Suite";
            default -> {
                System.out.println("Invalid choice.");
                return;
            }
        }

        System.out.print("Enter Number of Days: ");
        int days = sc.nextInt();

        Reservation res = new Reservation(nextId++, name, roomType, days);
        reservations.add(res);
        saveReservations();
        System.out.println("Booking Confirmed! Reservation ID: " + res.id);
    }

    private static void viewReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            System.out.println("\n--- All Reservations ---");
            for (Reservation r : reservations) {
                System.out.println("ID: " + r.id + ", Name: " + r.customerName +
                                   ", Room: " + r.roomType + ", Days: " + r.days);
            }
        }
    }

    private static void cancelReservation(Scanner sc) {
        System.out.print("Enter Reservation ID to cancel: ");
        int id = sc.nextInt();

        Reservation toRemove = null;
        for (Reservation r : reservations) {
            if (r.id == id) {
                toRemove = r;
                break;
            }
        }

        if (toRemove != null) {
            reservations.remove(toRemove);
            saveReservations();
            System.out.println("Reservation cancelled.");
        } else {
            System.out.println("Reservation not found.");
        }
    }

    private static void saveReservations() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Reservation r : reservations) {
                pw.println(r);
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());

        }
    }

    private static void loadReservations() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                Reservation res = Reservation.fromString(sc.nextLine());
                reservations.add(res);
                if (res.id >= nextId) {
                    nextId = res.id + 1;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }
}
