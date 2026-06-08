import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private List<Student> students = new ArrayList<>();
    private List<Equipment> inventory = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private DiscountPolicy discountPolicy;
    private int reservationCounter = 1;

    public ReservationService(DiscountPolicy discountPolicy) {
        this.discountPolicy = discountPolicy;
    }

    public void addStudent(Student student) { students.add(student); }
    public void addEquipment(Equipment equipment) { inventory.add(equipment); }
    public List<Student> getStudents() { return students; }
    public List<Equipment> getInventory() { return inventory; }

    public Reservation createReservation(String studentId, String equipmentId, int days) throws ReservationException {
        if (days < 1 || days > 14) throw new ReservationException("Number of days must be between 1 and 14.");

        Student student = students.stream().filter(s -> s.getId().equals(studentId)).findFirst()
                .orElseThrow(() -> new ReservationException("Student not found."));

        Equipment equipment = inventory.stream().filter(e -> e.getId().equals(equipmentId)).findFirst()
                .orElseThrow(() -> new ReservationException("Equipment not found."));

        if (!equipment.isAvailable()) throw new ReservationException("Equipment " + equipment.getId() + " is currently unavailable.");

        equipment.setAvailable(false);
        String resId = String.format("R%03d", reservationCounter++);
        Reservation reservation = new Reservation(resId, student, equipment, days);
        reservations.add(reservation);

        return reservation;
    }

    public void returnEquipment(String reservationId) throws ReservationException {
        Reservation res = reservations.stream().filter(r -> r.getId().equals(reservationId)).findFirst()
                .orElseThrow(() -> new ReservationException("Reservation not found."));

        if (res.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException("This reservation is already closed or cancelled.");
        }

        res.markAsReturned();
        res.getEquipment().setAvailable(true);

        double cost = res.calculateTotalCost(discountPolicy);
        int earnedPoints = (int) (cost / 10);
        res.getStudent().addLoyaltyPoints(earnedPoints);

        System.out.println("Equipment returned. The student received " + earnedPoints + " loyalty points.");
    }

    public void printActiveReservations() {
        System.out.println("--- Active Reservations ---");
        reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE)
                .forEach(r -> System.out.println(r.getDisplayText()));
    }

    public void printReport() {
        System.out.println("--- Report ---");
        double totalRevenue = 0;
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.RETURNED) {
                totalRevenue += r.calculateTotalCost(discountPolicy);
                System.out.println(r.getDisplayText());
            }
        }
        System.out.printf("Total revenue: %.2f PLN\n", totalRevenue);

        students.stream()
                .max((s1, s2) -> Integer.compare(s1.getLoyaltyPoints(), s2.getLoyaltyPoints()))
                .ifPresent(s -> System.out.println("Best student: " + s.getFullName() + " (" + s.getLoyaltyPoints() + " points)"));
    }
}
