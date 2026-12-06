import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.*;

/** Hotel Room Check-In Allocation Vault (interactive). Save as hotel.java */
public class hotel {

    enum RoomType {
        REGULAR(2500, 2), DELUXE(4500, 3), SUITE(8000, 5);
        final double rate; final int capacity;
        RoomType(double rate, int capacity) { this.rate = rate; this.capacity = capacity; }
        RoomType next() { return ordinal() + 1 < values().length ? values()[ordinal() + 1] : null; }
    }

    enum Season {
        OFF_PEAK(0), SHOULDER(.15), PEAK(.35), FESTIVAL(.50);
        final double premium;
        Season(double premium) { this.premium = premium; }
        static Season of(LocalDate d) {
            int m = d.getMonthValue(), day = d.getDayOfMonth();
            if ((m == 12 && day >= 22) || (m == 1 && day <= 2) || (m == 10 && day >= 25) || (m == 11 && day <= 5)) return FESTIVAL;
            if (m >= 11 || m <= 2) return PEAK;
            return (m == 3 || m >= 9) ? SHOULDER : OFF_PEAK;
        }
    }

    enum Status { CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED }

    static class Room {
        final int number; final RoomType type;
        Room(int number, RoomType type) { this.number = number; this.type = type; }
    }

    static class Booking {
        static int seq = 5000;
        final int id = ++seq;
        final String guest; final Room room; final LocalDate in, out;
        final double total; final boolean upgraded; Status status = Status.CONFIRMED;
        Booking(String guest, Room room, LocalDate in, LocalDate out, double total, boolean upgraded) {
            this.guest = guest; this.room = room; this.in = in; this.out = out; this.total = total; this.upgraded = upgraded;
        }
        boolean active() { return status == Status.CONFIRMED || status == Status.CHECKED_IN; }
        boolean overlaps(LocalDate i, LocalDate o) { return active() && in.isBefore(o) && i.isBefore(out); }
        @Override public String toString() {
            return String.format("#%d %-10s Room %d %-8s %s -> %s %-11s Rs %.2f%s", id, guest, room.number,
                    room.type, in, out, status, total, upgraded ? "  (free upgrade)" : "");
        }
    }

    // ---------- the vault ----------
    final List<Room> rooms = new ArrayList<>();
    final List<Booking> bookings = new ArrayList<>();
    final PriorityQueue<Booking> schedule = new PriorityQueue<>(Comparator.comparing((Booking b) -> b.in));

    // Overloaded pricing: base + seasonal premium + 10% Fri/Sat surcharge, 12% GST
    double price(RoomType t, LocalDate in, LocalDate out) {
        double sum = 0;
        for (LocalDate d = in; d.isBefore(out); d = d.plusDays(1)) {
            boolean weekend = d.getDayOfWeek() == DayOfWeek.FRIDAY || d.getDayOfWeek() == DayOfWeek.SATURDAY;
            sum += t.rate * (1 + Season.of(d).premium + (weekend ? .10 : 0));
        }
        return sum * 1.12;
    }
    double price(RoomType t, LocalDate in, int nights) { return price(t, in, in.plusDays(nights)); }
    double price(RoomType t, LocalDate in, int nights, boolean loyalty) {
        return price(t, in, nights) * (loyalty ? .92 : 1);
    }

    // Overloaded availability
    List<Room> available(LocalDate in, LocalDate out) {
        return rooms.stream().filter(r -> bookings.stream().noneMatch(b -> b.room == r && b.overlaps(in, out))).collect(Collectors.toList());
    }
    List<Room> available(RoomType t, LocalDate in, LocalDate out) {
        return available(in, out).stream().filter(r -> r.type == t).collect(Collectors.toList());
    }
    List<Room> available(RoomType t, LocalDate in, int nights) { return available(t, in, in.plusDays(nights)); }

    // Overloaded allocation: match request to a room, upgrading if allowed
    Booking allocate(String guest, RoomType want, LocalDate in, int nights, int people, boolean loyalty, boolean upgrade) {
        for (RoomType t = want; t != null && (t == want || upgrade); t = t.next()) {
            if (t.capacity < people) continue;
            List<Room> free = available(t, in, nights);
            if (free.isEmpty()) continue;
            Booking b = new Booking(guest, free.get(0), in, in.plusDays(nights),
                    price(want, in, nights, loyalty), t != want);   // upgrade billed at requested tier
            bookings.add(b); schedule.add(b);
            return b;
        }
        return null;
    }
    Booking allocate(String guest, RoomType want, LocalDate in, int nights) {
        return allocate(guest, want, in, nights, 1, false, true);
    }

    // Overloaded check-in: by date (whole schedule) or by booking id
    List<Booking> checkIn(LocalDate today) {
        List<Booking> done = new ArrayList<>();
        while (!schedule.isEmpty() && !schedule.peek().in.isAfter(today)) {
            Booking b = schedule.poll();
            if (b.status == Status.CONFIRMED) { b.status = Status.CHECKED_IN; done.add(b); }
        }
        return done;
    }
    boolean checkIn(int id, LocalDate today) {
        for (Booking b : bookings)
            if (b.id == id && b.status == Status.CONFIRMED && !today.isBefore(b.in)) {
                schedule.remove(b); b.status = Status.CHECKED_IN; return true;
            }
        return false;
    }
    boolean cancel(int id) {
        for (Booking b : bookings)
            if (b.id == id && b.status == Status.CONFIRMED) { schedule.remove(b); b.status = Status.CANCELLED; return true; }
        return false;
    }
    boolean checkOut(int id) {
        for (Booking b : bookings)
            if (b.id == id && b.status == Status.CHECKED_IN) { b.status = Status.CHECKED_OUT; return true; }
        return false;
    }

    // ---------- input helpers ----------
    static final Scanner sc = new Scanner(System.in);

    static String readText(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine().trim() : "0";
    }
    static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readText(prompt)); }
            catch (NumberFormatException e) { System.out.println("  Enter a whole number."); }
        }
    }
    static LocalDate readDate(String prompt) {
        while (true) {
            try { return LocalDate.parse(readText(prompt)); }
            catch (DateTimeParseException e) { System.out.println("  Use format yyyy-mm-dd (example 2026-12-24)."); }
        }
    }
    static RoomType readType() {
        while (true) {
            try { return RoomType.valueOf(readText("Room type (REGULAR / DELUXE / SUITE): ").toUpperCase()); }
            catch (IllegalArgumentException e) { System.out.println("  Unknown room type."); }
        }
    }
    static boolean readYes(String prompt) { return readText(prompt + " (y/n): ").equalsIgnoreCase("y"); }

    // ---------- menu ----------
    public static void main(String[] args) {
        hotel v = new hotel();
        int[] nums = {101, 102, 103, 201, 202, 301};
        RoomType[] types = {RoomType.REGULAR, RoomType.REGULAR, RoomType.REGULAR, RoomType.DELUXE, RoomType.DELUXE, RoomType.SUITE};
        for (int i = 0; i < nums.length; i++) v.rooms.add(new Room(nums[i], types[i]));

        System.out.println("=== HOTEL ROOM CHECK-IN ALLOCATION VAULT ===");
        while (true) {
            System.out.println("\n1. New booking        2. Price quote       3. Free rooms");
            System.out.println("4. Check-ins by date  5. Check in by id    6. Cancel booking");
            System.out.println("7. Check out          8. List bookings     0. Exit");
            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: {
                        String name = readText("Guest name: ");
                        boolean loyal = readYes("Loyalty member?");
                        RoomType t = readType();
                        LocalDate in = readDate("Check-in date (yyyy-mm-dd): ");
                        int nights = readInt("Nights: ");
                        int people = readInt("Number of guests: ");
                        boolean upg = readYes("Accept free upgrade if room type is full?");
                        Booking b = v.allocate(name, t, in, nights, people, loyal, upg);
                        System.out.println(b == null ? "  No matching room available for that request."
                                : "  Allocated: " + b + "\n  Season on arrival: " + Season.of(in));
                        break;
                    }
                    case 2: {
                        RoomType t = readType();
                        LocalDate in = readDate("Check-in date (yyyy-mm-dd): ");
                        int nights = readInt("Nights: ");
                        boolean loyal = readYes("Loyalty member?");
                        System.out.printf("  Season: %s | Total with GST: Rs %.2f%n", Season.of(in), v.price(t, in, nights, loyal));
                        break;
                    }
                    case 3: {
                        LocalDate in = readDate("Check-in date (yyyy-mm-dd): ");
                        int nights = readInt("Nights: ");
                        List<Room> free = v.available(in, in.plusDays(nights));
                        if (free.isEmpty()) System.out.println("  No rooms free.");
                        for (Room r : free) System.out.println("  Room " + r.number + " " + r.type);
                        break;
                    }
                    case 4: {
                        List<Booking> done = v.checkIn(readDate("Today's date (yyyy-mm-dd): "));
                        System.out.println("  Checked in: " + done.size());
                        for (Booking b : done) System.out.println("  " + b);
                        break;
                    }
                    case 5: {
                        int id = readInt("Booking id: ");
                        LocalDate today = readDate("Today's date (yyyy-mm-dd): ");
                        System.out.println(v.checkIn(id, today) ? "  Checked in." : "  Cannot check in (not found, too early, or not confirmed).");
                        break;
                    }
                    case 6:
                        System.out.println(v.cancel(readInt("Booking id: ")) ? "  Cancelled." : "  Cannot cancel (only confirmed bookings).");
                        break;
                    case 7:
                        System.out.println(v.checkOut(readInt("Booking id: ")) ? "  Checked out." : "  Cannot check out (guest must be checked in).");
                        break;
                    case 8:
                        if (v.bookings.isEmpty()) System.out.println("  No bookings yet.");
                        for (Booking b : v.bookings) System.out.println("  " + b);
                        break;
                    case 0:
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("  Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }
}