public class Reservation implements Displayable {
    private String id;
    private Student student;
    private Equipment equipment;
    private int days;
    private ReservationStatus status;

    public Reservation(String id, Student student, Equipment equipment, int days) {
        this.id = id;
        this.student = student;
        this.equipment = equipment;
        this.days = days;
        this.status = ReservationStatus.ACTIVE;
    }

    public double calculateTotalCost(DiscountPolicy discountPolicy) {
        double priceBeforeDiscount = equipment.calculateDailyPrice() * days;
        return discountPolicy.applyDiscount(student, priceBeforeDiscount);
    }

    public void markAsReturned() { this.status = ReservationStatus.RETURNED; }
    public String getId() { return id; }
    public ReservationStatus getStatus() { return status; }
    public Student getStudent() { return student; }
    public Equipment getEquipment() { return equipment; }

    @Override
    public String getDisplayText() {
        return String.format("Reservation %s | Student: %s | Equipment: %s | Status: %s",
                id, student.getFullName(), equipment.getName(), status);
    }
}