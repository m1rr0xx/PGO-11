import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ReservationService service = new ReservationService(new LoyaltyDiscountPolicy());
        initData(service);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Display the list of students\n2. Display the list of equipment\n3. Create a new reservation\n4. Return equipment\n5. Display active reservations\n6. Display a report\n0. Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        service.getStudents().forEach(s -> System.out.println(s.getId() + " - " + s.getFullName() + " (" + s.getLoyaltyPoints() + " pts)"));
                        break;
                    case "2":
                        service.getInventory().forEach(e -> System.out.println(e.getDisplayText()));
                        break;
                    case "3":
                        System.out.print("Enter student id: "); String sId = scanner.nextLine();
                        System.out.print("Enter equipment id: "); String eId = scanner.nextLine();
                        System.out.print("Enter number of days: "); int days = Integer.parseInt(scanner.nextLine());

                        Reservation res = service.createReservation(sId, eId, days);
                        System.out.println("Reservation " + res.getId() + " created.");
                        System.out.println("Equipment: " + res.getEquipment().getName());
                        System.out.printf("Cost: %.2f PLN\n", res.calculateTotalCost(new LoyaltyDiscountPolicy()));
                        System.out.println("Status: " + res.getStatus());
                        break;
                    case "4":
                        System.out.print("Enter reservation id: "); String rId = scanner.nextLine();
                        service.returnEquipment(rId);
                        break;
                    case "5":
                        service.printActiveReservations();
                        break;
                    case "6":
                        service.printReport();
                        break;
                    case "0":
                        System.out.println("Exiting the program...");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (ReservationException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private static void initData(ReservationService service) {
        service.addStudent(new Student("S001", "Anna Kowalska", "12c", 120));
        service.addStudent(new Student("S002", "Marek Nowak", "12c", 40));
        service.addStudent(new Student("S003", "Julia Zielinska", "13a", 0));

        service.addEquipment(new LaptopSet("E001", "Lenovo ThinkPad Lab", 80, 32, true));
        service.addEquipment(new LaptopSet("E002", "Dell XPS Demo", 100, 16, false));
        service.addEquipment(new CameraKit("E003", "Sony Content Kit", 90, 3, true));
        service.addEquipment(new CameraKit("E004", "Canon Interview Kit", 70, 1, true));
    }
}