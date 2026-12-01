// Implemented by PANKAJ GOWDA S
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AppointmentScheduler {
    public static final int SLOT_MINUTES = 30;
    private static final LocalTime OPENING_TIME = LocalTime.of(8, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(18, 0);

    public enum ConflictType {
        DOCTOR_BUSY, PATIENT_BUSY, DUPLICATE
    }

    public static class ScheduleConflictException extends IllegalStateException {
        private final ConflictType conflictType;

        public ScheduleConflictException(ConflictType conflictType, String message) {
            super(message);
            this.conflictType = conflictType;
        }

        public ConflictType getConflictType() {
            return conflictType;
        }
    }

    private final Map<String, Appointment> appointments = new LinkedHashMap<>();
    private int nextAppointmentNumber = 1;

    public synchronized Appointment bookAppointment(String patientId, String doctorId, LocalDateTime dateTime) {
        validateAppointmentTime(dateTime);
        for (Appointment existing : appointments.values()) {
            if (existing.getStatus() != Appointment.Status.SCHEDULED) {
                continue;
            }
            if (existing.getPatientId().equals(patientId) && existing.getAppointmentDateTime().equals(dateTime)) {
                throw new ScheduleConflictException(ConflictType.DUPLICATE,
                        "This patient already has an appointment at that time.");
            }
            if (existing.getPatientId().equals(patientId) && overlaps(existing.getAppointmentDateTime(), dateTime)) {
                throw new ScheduleConflictException(ConflictType.PATIENT_BUSY,
                        "The patient already has an overlapping appointment.");
            }
            if (existing.getDoctorId().equals(doctorId) && overlaps(existing.getAppointmentDateTime(), dateTime)) {
                throw new ScheduleConflictException(ConflictType.DOCTOR_BUSY,
                        "The doctor already has an overlapping appointment.");
            }
        }

        String id;
        do {
            id = String.format("A%04d", nextAppointmentNumber++);
        } while (appointments.containsKey(id));
        Appointment appointment = new Appointment(id, patientId, doctorId, dateTime);
        appointments.put(id, appointment);
        return appointment;
    }

    public static void validateAppointmentTime(LocalDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Appointment date and time cannot be null.");
        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment must be in the future.");
        }
        if (dateTime.getSecond() != 0 || dateTime.getNano() != 0
                || (dateTime.getMinute() != 0 && dateTime.getMinute() != 30)) {
            throw new IllegalArgumentException("Appointments must start on a 30-minute slot (:00 or :30).");
        }
        LocalTime time = dateTime.toLocalTime();
        if (time.isBefore(OPENING_TIME) || time.plusMinutes(SLOT_MINUTES).isAfter(CLOSING_TIME)) {
            throw new IllegalArgumentException("Appointment time must be between 08:00 and 17:30.");
        }
    }

    private static boolean overlaps(LocalDateTime first, LocalDateTime second) {
        LocalDateTime firstEnd = first.plusMinutes(SLOT_MINUTES);
        LocalDateTime secondEnd = second.plusMinutes(SLOT_MINUTES);
        return first.isBefore(secondEnd) && second.isBefore(firstEnd);
    }

    public synchronized Appointment cancelAppointment(String appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        appointment.cancel();
        return appointment;
    }

    public synchronized Appointment getAppointment(String appointmentId) {
        Appointment appointment = appointments.get(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found: " + appointmentId);
        }
        return appointment;
    }

    public synchronized List<Appointment> getAppointments() {
        return Collections.unmodifiableList(new ArrayList<>(appointments.values()));
    }

    public synchronized List<Appointment> getScheduledAppointments() {
        List<Appointment> scheduled = new ArrayList<>();
        for (Appointment appointment : appointments.values()) {
            if (appointment.getStatus() == Appointment.Status.SCHEDULED) {
                scheduled.add(appointment);
            }
        }
        return Collections.unmodifiableList(scheduled);
    }
}
