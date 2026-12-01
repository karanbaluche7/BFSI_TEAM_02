// Implemented by PRIYANKA G
import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment {
    public enum Status {
        SCHEDULED, CANCELLED, COMPLETED
    }

    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime appointmentDateTime;
    private Status status;

    public Appointment(String appointmentId, String patientId, String doctorId, LocalDateTime appointmentDateTime) {
        this.appointmentId = requireText(appointmentId, "Appointment ID");
        this.patientId = requireText(patientId, "Patient ID");
        this.doctorId = requireText(doctorId, "Doctor ID");
        this.appointmentDateTime = Objects.requireNonNull(appointmentDateTime, "Appointment time cannot be null");
        this.status = Status.SCHEDULED;
    }

    private static String requireText(String value, String label) {
        String result = Objects.requireNonNull(value, label + " cannot be null").trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return result;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public Status getStatus() {
        return status;
    }

    public void cancel() {
        if (status != Status.SCHEDULED) {
            throw new IllegalStateException("Only a scheduled appointment can be cancelled.");
        }
        status = Status.CANCELLED;
    }

    public void complete() {
        if (status != Status.SCHEDULED) {
            throw new IllegalStateException("Only a scheduled appointment can be completed.");
        }
        status = Status.COMPLETED;
    }

    @Override
    public String toString() {
        return String.format("%s | patient %s | doctor %s | %s | %s",
                appointmentId, patientId, doctorId, appointmentDateTime.toString().replace('T', ' '), status);
    }
}
