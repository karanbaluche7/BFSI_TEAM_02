//Implemented by CHANDINI NARAYAN
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class HospitalSystem {
    public static class BookingResult {
        private final Appointment appointment;
        private final WaitRequest waitRequest;

        private BookingResult(Appointment appointment, WaitRequest waitRequest) {
            this.appointment = appointment;
            this.waitRequest = waitRequest;
        }

        public static BookingResult booked(Appointment appointment) {
            return new BookingResult(appointment, null);
        }

        public static BookingResult waitlisted(WaitRequest request) {
            return new BookingResult(null, request);
        }

        public boolean isBooked() {
            return appointment != null;
        }

        public Optional<Appointment> getAppointment() {
            return Optional.ofNullable(appointment);
        }

        public Optional<WaitRequest> getWaitRequest() {
            return Optional.ofNullable(waitRequest);
        }
    }

    public static class CancellationResult {
        private final Appointment cancelledAppointment;
        private final Appointment promotedAppointment;

        private CancellationResult(Appointment cancelledAppointment, Appointment promotedAppointment) {
            this.cancelledAppointment = cancelledAppointment;
            this.promotedAppointment = promotedAppointment;
        }

        public Appointment getCancelledAppointment() {
            return cancelledAppointment;
        }

        public Optional<Appointment> getPromotedAppointment() {
            return Optional.ofNullable(promotedAppointment);
        }
    }

    private final PatientManager patientManager = new PatientManager();
    private final Map<String, Doctor> doctors = new LinkedHashMap<>();
    private final AppointmentScheduler scheduler = new AppointmentScheduler();
    private final AppointmentSearch appointmentSearch = new AppointmentSearch(scheduler);
    private final WaitingListManager waitingListManager = new WaitingListManager();
    private final Map<String, Billing> billsByAppointment = new LinkedHashMap<>();
    private int nextDoctorNumber = 1;
    private int nextBillNumber = 1;

    public Patient registerPatient(String name, int age, String gender, String phoneNumber, String address) {
        return patientManager.registerPatient(name, age, gender, phoneNumber, address);
    }

    public List<Patient> getPatients() {
        return patientManager.getPatients();
    }

    public Doctor registerDoctor(String name, String specialization, BigDecimal consultationFee) {
        Objects.requireNonNull(consultationFee, "Consultation fee cannot be null");
        String id;
        do {
            id = String.format("D%04d", nextDoctorNumber++);
        } while (doctors.containsKey(id));
        Doctor doctor = new Doctor(id, name, specialization, consultationFee);
        doctors.put(id, doctor);
        return doctor;
    }

    public Doctor getDoctor(String doctorId) {
        Doctor doctor = doctors.get(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found: " + doctorId);
        }
        return doctor;
    }

    public List<Doctor> getDoctors() {
        return Collections.unmodifiableList(new ArrayList<>(doctors.values()));
    }

    public BookingResult requestAppointment(String patientId, String doctorId,
                                           LocalDateTime dateTime, boolean emergency) {
        patientManager.getPatient(patientId);
        getDoctor(doctorId);
        try {
            return BookingResult.booked(scheduler.bookAppointment(patientId, doctorId, dateTime));
        } catch (AppointmentScheduler.ScheduleConflictException conflict) {
            if (conflict.getConflictType() != AppointmentScheduler.ConflictType.DOCTOR_BUSY) {
                throw conflict;
            }
            return BookingResult.waitlisted(waitingListManager.addRequest(patientId, doctorId, dateTime, emergency));
        }
    }

    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime dateTime) {
        patientManager.getPatient(patientId);
        getDoctor(doctorId);
        return scheduler.bookAppointment(patientId, doctorId, dateTime);
    }

    public CancellationResult cancelAppointment(String appointmentId) {
        Appointment cancelled = scheduler.cancelAppointment(appointmentId);
        Appointment promoted = waitingListManager.promoteNextEligible(cancelled.getDoctorId(), scheduler);
        return new CancellationResult(cancelled, promoted);
    }

    public AppointmentSearch getAppointmentSearch() {
        return appointmentSearch;
    }

    public List<Appointment> getAppointments() {
        return scheduler.getAppointments();
    }

    public List<WaitRequest> getWaitingList() {
        return waitingListManager.getRequests();
    }

    public Billing generateBill(String appointmentId) {
        Appointment appointment = scheduler.getAppointment(appointmentId);
        if (appointment.getStatus() != Appointment.Status.SCHEDULED
                && appointment.getStatus() != Appointment.Status.COMPLETED) {
            throw new IllegalStateException("A cancelled appointment cannot be billed.");
        }
        if (billsByAppointment.containsKey(appointmentId)) {
            throw new IllegalStateException("A bill has already been generated for this appointment.");
        }
        Patient patient = patientManager.getPatient(appointment.getPatientId());
        Doctor doctor = getDoctor(appointment.getDoctorId());
        String billId = String.format("B%04d", nextBillNumber++);
        Billing bill = Billing.create(billId, appointment, patient, doctor);
        billsByAppointment.put(appointmentId, bill);
        return bill;
    }
}
