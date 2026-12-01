// Implemented by SHARANU DODAMANI
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public class Billing {
    private static final BigDecimal SERVICE_RATE = new BigDecimal("0.05");
    private final String billId;
    private final String appointmentId;
    private final String patientId;
    private final BigDecimal consultationFee;
    private final BigDecimal serviceCharge;
    private final BigDecimal discount;
    private final BigDecimal total;
    private final LocalDateTime generatedAt;

    private Billing(String billId, Appointment appointment, Patient patient, Doctor doctor) {
        this.billId = billId;
        this.appointmentId = appointment.getAppointmentId();
        this.patientId = patient.getPatientId();
        this.consultationFee = doctor.getConsultationFee();
        this.serviceCharge = consultationFee.multiply(SERVICE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountRate = patient.getAge() >= 60
                ? new BigDecimal("0.10")
                : consultationFee.compareTo(new BigDecimal("1000.00")) >= 0
                    ? new BigDecimal("0.05") : BigDecimal.ZERO;
        this.discount = consultationFee.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        this.total = consultationFee.add(serviceCharge).subtract(discount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        this.generatedAt = LocalDateTime.now();
    }

    public static Billing create(String billId, Appointment appointment, Patient patient, Doctor doctor) {
        Objects.requireNonNull(appointment, "Appointment cannot be null");
        Objects.requireNonNull(patient, "Patient cannot be null");
        Objects.requireNonNull(doctor, "Doctor cannot be null");
        return new Billing(billId, appointment, patient, doctor);
    }

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String toString() {
        return String.format("Bill %s | appointment %s | patient %s%nConsultation: %s%nService charge (5%%): %s"
                        + "%nDiscount: %s%nTOTAL: %s%nGenerated: %s",
                billId, appointmentId, patientId, consultationFee.toPlainString(),
                serviceCharge.toPlainString(), discount.toPlainString(), total.toPlainString(),
                generatedAt.toString().replace('T', ' '));
    }
}
