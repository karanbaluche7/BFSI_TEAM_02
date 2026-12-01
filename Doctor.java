//  Implemented by PALLAVI PRADHANYA
import java.math.BigDecimal;
import java.util.Objects;

public class Doctor extends Person {
    private final String doctorId;
    private String specialization;
    private BigDecimal consultationFee;

    public Doctor(String doctorId, String name, String specialization, BigDecimal consultationFee) {
        super(name);
        this.doctorId = requireText(doctorId, "Doctor ID");
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
    }

    private static String requireText(String value, String label) {
        String result = Objects.requireNonNull(value, label + " cannot be null").trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return result;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = requireText(specialization, "Specialization");
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        BigDecimal value = Objects.requireNonNull(consultationFee, "Consultation fee cannot be null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.consultationFee = value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String toString() {
        return String.format("%s | Dr. %s | %s | consultation %s",
                doctorId, getName(), specialization, consultationFee.toPlainString());
    }
}
