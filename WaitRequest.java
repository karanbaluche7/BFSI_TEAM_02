// Implemented by AYUSH H
import java.time.LocalDateTime;
import java.util.Objects;

public class WaitRequest implements Comparable<WaitRequest> {
    private final String requestId;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime requestedDateTime;
    private final boolean emergency;
    private final LocalDateTime requestedAt;

    public WaitRequest(String requestId, String patientId, String doctorId,
                       LocalDateTime requestedDateTime, boolean emergency) {
        this.requestId = requireText(requestId, "Request ID");
        this.patientId = requireText(patientId, "Patient ID");
        this.doctorId = requireText(doctorId, "Doctor ID");
        this.requestedDateTime = Objects.requireNonNull(requestedDateTime, "Requested appointment time cannot be null");
        this.emergency = emergency;
        this.requestedAt = LocalDateTime.now();
    }

    private static String requireText(String value, String label) {
        String result = Objects.requireNonNull(value, label + " cannot be null").trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return result;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    public boolean isEmergency() {
        return emergency;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    @Override
    public int compareTo(WaitRequest other) {
        int priority = Boolean.compare(other.emergency, emergency);
        if (priority != 0) {
            return priority;
        }
        int arrival = requestedAt.compareTo(other.requestedAt);
        return arrival != 0 ? arrival : requestId.compareTo(other.requestId);
    }

    @Override
    public String toString() {
        return String.format("%s | patient %s | doctor %s | %s | %s",
                requestId, patientId, doctorId, requestedDateTime.toString().replace('T', ' '),
                emergency ? "EMERGENCY" : "Standard");
    }
}
