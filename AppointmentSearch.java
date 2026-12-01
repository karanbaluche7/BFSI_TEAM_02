//  Implemented by SAICHYTHANYA H C B
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppointmentSearch {
    private final AppointmentScheduler scheduler;

    public AppointmentSearch(AppointmentScheduler scheduler) {
        this.scheduler = scheduler;
    }

    public Appointment searchByAppointmentId(String appointmentId) {
        return scheduler.getAppointment(appointmentId);
    }

    public List<Appointment> searchByPatientId(String patientId) {
        return filter(patientId, null);
    }

    public List<Appointment> searchByDoctorId(String doctorId) {
        return filter(null, doctorId);
    }

    private List<Appointment> filter(String patientId, String doctorId) {
        List<Appointment> matches = new ArrayList<>();
        for (Appointment appointment : scheduler.getAppointments()) {
            if ((patientId == null || appointment.getPatientId().equals(patientId))
                    && (doctorId == null || appointment.getDoctorId().equals(doctorId))) {
                matches.add(appointment);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}
