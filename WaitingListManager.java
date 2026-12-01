// Implemented by AYUSH H
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class WaitingListManager {
    private final Queue<WaitRequest> requests = new PriorityQueue<>();
    private int nextRequestNumber = 1;

    public synchronized WaitRequest addRequest(String patientId, String doctorId,
                                               LocalDateTime requestedDateTime, boolean emergency) {
        for (WaitRequest request : requests) {
            if (request.getPatientId().equals(patientId)
                    && request.getDoctorId().equals(doctorId)
                    && request.getRequestedDateTime().equals(requestedDateTime)) {
                throw new IllegalArgumentException("This patient is already on the waiting list for that slot.");
            }
        }
        String id = String.format("W%04d", nextRequestNumber++);
        WaitRequest request = new WaitRequest(id, patientId, doctorId, requestedDateTime, emergency);
        requests.add(request);
        return request;
    }

    public synchronized List<WaitRequest> getRequests() {
        List<WaitRequest> result = new ArrayList<>(requests);
        Collections.sort(result);
        return Collections.unmodifiableList(result);
    }

    /**
     * Promotes at most one eligible request for the freed doctor's schedule.
     * A request that is still blocked remains queued for a later cancellation.
     */
    public synchronized Appointment promoteNextEligible(String doctorId, AppointmentScheduler scheduler) {
        List<WaitRequest> ordered = getRequests();
        for (WaitRequest request : ordered) {
            if (!request.getDoctorId().equals(doctorId)) {
                continue;
            }
            try {
                Appointment appointment = scheduler.bookAppointment(
                        request.getPatientId(), request.getDoctorId(), request.getRequestedDateTime());
                requests.remove(request);
                return appointment;
            } catch (AppointmentScheduler.ScheduleConflictException conflict) {
                if (conflict.getConflictType() == AppointmentScheduler.ConflictType.DUPLICATE
                        || conflict.getConflictType() == AppointmentScheduler.ConflictType.PATIENT_BUSY) {
                    requests.remove(request);
                }
            } catch (IllegalArgumentException invalidRequest) {
                requests.remove(request);
            }
        }
        return null;
    }
}
