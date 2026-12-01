import java.util.Objects;

public class Patient extends Person {
    private final String patientId;
    private int age;
    private String gender;
    private String phoneNumber;
    private String address;

    public Patient(String patientId, String name, int age, String gender, String phoneNumber, String address) {
        super(name);
        this.patientId = requireText(patientId, "Patient ID");
        setAge(age);
        setGender(gender);
        setPhoneNumber(phoneNumber);
        setAddress(address);
    }

    private static String requireText(String value, String label) {
        String result = Objects.requireNonNull(value, label + " cannot be null").trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return result;
    }

    public String getPatientId() {
        return patientId;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = requireText(gender, "Gender");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        String value = requireText(phoneNumber, "Phone number");
        if (!value.matches("[+0-9() .-]{7,20}")) {
            throw new IllegalArgumentException("Phone number must contain 7 to 20 valid phone characters.");
        }
        this.phoneNumber = value;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = requireText(address, "Address");
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String toString() {
        return String.format("%s | %s | age %d | %s | %s | %s",
                patientId, getName(), age, gender, phoneNumber, address);
    }
}
