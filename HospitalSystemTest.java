// Implemented by DONIT JIJU
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class HospitalSystemTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("successful patient registration", HospitalSystemTest::testPatientRegistration);
        run("successful doctor registration", HospitalSystemTest::testDoctorRegistration);
        run("successful appointment booking", HospitalSystemTest::testAppointmentBooking);
        run("duplicate appointment prevention", HospitalSystemTest::testDuplicateAppointment);
        run("doctor schedule conflict prevention", HospitalSystemTest::testDoctorConflict);
        run("appointment cancellation", HospitalSystemTest::testCancellation);
        run("waiting-list emergency promotion", HospitalSystemTest::testWaitingListPromotion);
        run("appointment search by identifiers", HospitalSystemTest::testSearch);
        run("billing calculation and repeat protection", HospitalSystemTest::testBilling);
        run("invalid appointment date and slot", HospitalSystemTest::testInvalidAppointmentTime);
        System.out.printf("%nResults: %d passed, %d failed.%n", passed, failed);
        if (failed > 0) {
            throw new AssertionError("HospitalSystem tests failed.");
        }
    }

    private static void testPatientRegistration() {
        HospitalSystem hospital = new HospitalSystem();
        Patient patient = hospital.registerPatient("Asha Rao", 34, "Female", "9876543210", "Bengaluru");
        check(patient.getPatientId().equals("P0001"), "first patient ID should be generated");
        check(hospital.getPatients().size() == 1, "patient should be stored");
        check(patient.getName().equals("Asha Rao") && patient.getAge() == 34, "patient data should be retained");
    }

    private static void testDoctorRegistration() {
        HospitalSystem hospital = new HospitalSystem();
        Doctor doctor = hospital.registerDoctor("Mohan", "Cardiology", new BigDecimal("750"));
        check(doctor.getDoctorId().equals("D0001"), "first doctor ID should be generated");
        check(hospital.getDoctors().contains(doctor), "doctor should be listed");
        check(doctor.getRole().equals("Doctor"), "person role should be polymorphic");
    }

    private static void testAppointmentBooking() {
        HospitalSystem hospital = preparedSystem();
        HospitalSystem.BookingResult result = hospital.requestAppointment("P0001", "D0001", slot(2, 9, 0), false);
        check(result.isBooked(), "appointment should be booked");
        Appointment appointment = result.getAppointment()
                .orElseThrow(() -> new AssertionError("Expected a booked appointment."));
        check(appointment.getAppointmentId().equals("A0001"), "appointment ID should be generated");
        check(appointment.getStatus() == Appointment.Status.SCHEDULED, "new appointment should be scheduled");
    }

    private static void testDuplicateAppointment() {
        HospitalSystem hospital = preparedSystem();
        LocalDateTime time = slot(3, 10, 0);
        hospital.bookAppointment("P0001", "D0001", time);
        expect(AppointmentScheduler.ScheduleConflictException.class,
                () -> hospital.bookAppointment("P0001", "D0001", time));
    }

    private static void testDoctorConflict() {
        HospitalSystem hospital = preparedSystem();
        LocalDateTime time = slot(4, 11, 0);
        hospital.bookAppointment("P0001", "D0001", time);
        expect(AppointmentScheduler.ScheduleConflictException.class,
                () -> hospital.bookAppointment("P0002", "D0001", time));
        HospitalSystem.BookingResult queued =
                hospital.requestAppointment("P0002", "D0001", time, false);
        check(!queued.isBooked() && hospital.getWaitingList().size() == 1,
                "request API should queue doctor-conflict requests");
    }

    private static void testCancellation() {
        HospitalSystem hospital = preparedSystem();
        Appointment appointment = hospital.bookAppointment("P0001", "D0001", slot(5, 9, 30));
        HospitalSystem.CancellationResult result = hospital.cancelAppointment(appointment.getAppointmentId());
        check(result.getCancelledAppointment().getStatus() == Appointment.Status.CANCELLED,
                "appointment should be marked cancelled");
        check(!result.getPromotedAppointment().isPresent(), "no waiting patient should be promoted");
    }

    private static void testWaitingListPromotion() {
        HospitalSystem hospital = preparedSystem();
        LocalDateTime time = slot(6, 14, 0);
        Appointment booked = hospital.bookAppointment("P0001", "D0001", time);
        hospital.requestAppointment("P0002", "D0001", time, false);
        hospital.requestAppointment("P0003", "D0001", time, true);
        check(hospital.getWaitingList().get(0).getPatientId().equals("P0003"),
                "emergency request should be first");
        HospitalSystem.CancellationResult result = hospital.cancelAppointment(booked.getAppointmentId());
        Appointment promoted = result.getPromotedAppointment()
                .orElseThrow(() -> new AssertionError("Expected a waiting patient promotion."));
        check(promoted.getPatientId().equals("P0003"), "emergency patient should be promoted first");
        check(hospital.getWaitingList().size() == 1, "only promoted request should be removed");
    }

    private static void testSearch() {
        HospitalSystem hospital = preparedSystem();
        Appointment appointment = hospital.bookAppointment("P0001", "D0001", slot(7, 8, 30));
        AppointmentSearch search = hospital.getAppointmentSearch();
        check(search.searchByAppointmentId(appointment.getAppointmentId()) == appointment,
                "appointment ID search should return the appointment");
        check(search.searchByPatientId("P0001").size() == 1, "patient ID search should match");
        check(search.searchByDoctorId("D0001").size() == 1, "doctor ID search should match");
    }

    private static void testBilling() {
        HospitalSystem hospital = new HospitalSystem();
        Patient patient = hospital.registerPatient("Senior Patient", 65, "Female", "9876543210", "Mysuru");
        Doctor doctor = hospital.registerDoctor("Doctor", "General", new BigDecimal("1000.00"));
        Appointment appointment = hospital.bookAppointment(patient.getPatientId(), doctor.getDoctorId(), slot(8, 9, 0));
        Billing bill = hospital.generateBill(appointment.getAppointmentId());
        check(bill.getServiceCharge().compareTo(new BigDecimal("50.00")) == 0, "service charge should be 5%");
        check(bill.getDiscount().compareTo(new BigDecimal("100.00")) == 0, "senior discount should be 10%");
        check(bill.getTotal().compareTo(new BigDecimal("950.00")) == 0, "total should include fee, service and discount");
        expect(IllegalStateException.class, () -> hospital.generateBill(appointment.getAppointmentId()));
    }

    private static void testInvalidAppointmentTime() {
        expect(IllegalArgumentException.class,
                () -> AppointmentScheduler.validateAppointmentTime(LocalDateTime.now().minusDays(1)));
        LocalDateTime invalidSlot = LocalDate.now().plusDays(1).atTime(9, 15);
        expect(IllegalArgumentException.class, () -> AppointmentScheduler.validateAppointmentTime(invalidSlot));
    }

    private static HospitalSystem preparedSystem() {
        HospitalSystem hospital = new HospitalSystem();
        hospital.registerPatient("Patient One", 30, "Other", "9876543210", "Bengaluru");
        hospital.registerPatient("Patient Two", 40, "Other", "9876543211", "Mysuru");
        hospital.registerPatient("Patient Three", 50, "Other", "9876543212", "Hubballi");
        hospital.registerDoctor("Doctor One", "General", new BigDecimal("500"));
        return hospital;
    }

    private static LocalDateTime slot(int daysAhead, int hour, int minute) {
        return LocalDate.now().plusDays(daysAhead).atTime(hour, minute);
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable failure) {
            failed++;
            System.out.println("FAIL: " + name + " — " + failure);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expect(Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName() + " but got " + actual, actual);
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " but nothing was thrown.");
    }
}
