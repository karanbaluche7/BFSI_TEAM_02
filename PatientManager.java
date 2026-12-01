// Implemented by BHOOMIKA N 
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PatientManager {
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private int nextPatientNumber = 1;

    public synchronized Patient registerPatient(String name, int age, String gender,
                                                String phoneNumber, String address) {
        String id;
        do {
            id = String.format("P%04d", nextPatientNumber++);
        } while (patients.containsKey(id));
        Patient patient = new Patient(id, name, age, gender, phoneNumber, address);
        patients.put(id, patient);
        return patient;
    }

    public Patient getPatient(String patientId) {
        Patient patient = patients.get(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found: " + patientId);
        }
        return patient;
    }

    public boolean containsPatient(String patientId) {
        return patients.containsKey(patientId);
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(new ArrayList<>(patients.values()));
    }
}
