// Implemented by KARAN YADAVRAO
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final HospitalSystem hospital = new HospitalSystem();
    private final Scanner scanner;

    private Main(Scanner scanner) {
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        new Main(new Scanner(System.in)).run();
    }

    private void run() {
        System.out.println("=== Hospital Patient Appointment and Billing System ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1:
                        registerPatient();
                        break;
                    case 2:
                        registerDoctor();
                        break;
                    case 3:
                        viewPatients();
                        break;
                    case 4:
                        viewDoctors();
                        break;
                    case 5:
                        bookAppointment();
                        break;
                    case 6:
                        cancelAppointment();
                        break;
                    case 7:
                        searchAppointment();
                        break;
                    case 8:
                        viewAppointments();
                        break;
                    case 9:
                        generateBill();
                        break;
                    case 10:
                        viewWaitingList();
                        break;
                    case 11:
                        running = false;
                        break;
                    default:
                        System.out.println("Choose a number from 1 to 11.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Unable to complete operation: " + exception.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println("1. Register Patient\n"
                + "2. Register Doctor\n"
                + "3. View Patients\n"
                + "4. View Doctors\n"
                + "5. Book Appointment\n"
                + "6. Cancel Appointment\n"
                + "7. Search Appointment\n"
                + "8. View All Appointments\n"
                + "9. Generate Bill\n"
                + "10. View Waiting List\n"
                + "11. Exit");
    }

    private void registerPatient() {
        Patient patient = hospital.registerPatient(readText("Name: "), readInt("Age: "),
                readText("Gender: "), readText("Phone number: "), readText("Address: "));
        System.out.println("Patient registered: " + patient);
    }

    private void registerDoctor() {
        BigDecimal fee = readMoney("Consultation fee: ");
        Doctor doctor = hospital.registerDoctor(readText("Name: "), readText("Specialization: "), fee);
        System.out.println("Doctor registered: " + doctor);
    }

    private void viewPatients() {
        printLines("Patients", hospital.getPatients());
    }

    private void viewDoctors() {
        printLines("Doctors", hospital.getDoctors());
    }

    private void bookAppointment() {
        String patientId = readText("Patient ID: ");
        String doctorId = readText("Doctor ID: ");
        LocalDateTime dateTime = readDateTime();
        boolean emergency = readYesNo("Emergency priority (y/n)? ");
        HospitalSystem.BookingResult result = hospital.requestAppointment(patientId, doctorId, dateTime, emergency);
        if (result.isBooked()) {
            System.out.println("Appointment booked: " + result.getAppointment()
                    .orElseThrow(() -> new IllegalStateException("Booking result has no appointment.")));
        } else {
            System.out.println("Doctor is busy; request added to waiting list: "
                    + result.getWaitRequest()
                    .orElseThrow(() -> new IllegalStateException("Booking result has no wait request.")));
        }
    }

    private void cancelAppointment() {
        String id = readText("Appointment ID: ");
        HospitalSystem.CancellationResult result = hospital.cancelAppointment(id);
        System.out.println("Cancelled: " + result.getCancelledAppointment());
        result.getPromotedAppointment().ifPresent(appointment ->
                System.out.println("Waiting patient promoted: " + appointment));
    }

    private void searchAppointment() {
        int type = readInt("Search by 1) appointment ID, 2) patient ID, 3) doctor ID: ");
        if (type == 1) {
            System.out.println(hospital.getAppointmentSearch()
                    .searchByAppointmentId(readText("Appointment ID: ")));
        } else if (type == 2) {
            printLines("Matching appointments",
                    hospital.getAppointmentSearch().searchByPatientId(readText("Patient ID: ")));
        } else if (type == 3) {
            printLines("Matching appointments",
                    hospital.getAppointmentSearch().searchByDoctorId(readText("Doctor ID: ")));
        } else {
            System.out.println("Select 1, 2, or 3.");
        }
    }

    private void viewAppointments() {
        printLines("Appointments", hospital.getAppointments());
    }

    private void generateBill() {
        Billing bill = hospital.generateBill(readText("Appointment ID: "));
        System.out.println(bill);
    }

    private void viewWaitingList() {
        printLines("Waiting list (emergency requests first)", hospital.getWaitingList());
    }

    private LocalDateTime readDateTime() {
        while (true) {
            String value = readText("Appointment date/time (yyyy-MM-dd HH:mm): ").replace(' ', 'T');
            try {
                LocalDateTime dateTime = LocalDateTime.parse(value);
                AppointmentScheduler.validateAppointmentTime(dateTime);
                return dateTime;
            } catch (DateTimeParseException exception) {
                System.out.println("Use a valid date/time such as 2030-05-20 09:30.");
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            String value = readText(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private BigDecimal readMoney(String prompt) {
        while (true) {
            String value = readText(prompt);
            try {
                BigDecimal amount = new BigDecimal(value);
                if (amount.signum() < 0) {
                    System.out.println("Amount cannot be negative.");
                } else {
                    return amount;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid monetary amount.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value.equalsIgnoreCase("y") || value.equalsIgnoreCase("yes")) {
                return true;
            }
            if (value.equalsIgnoreCase("n") || value.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Enter y or n.");
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static void printLines(String title, List<?> values) {
        System.out.println("--- " + title + " ---");
        if (values.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        values.forEach(System.out::println);
    }
}
