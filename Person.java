import java.util.Objects;

/** Common identity shared by patients and doctors. */
public abstract class Person {
    private String name;

    protected Person(String name) {
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        String value = Objects.requireNonNull(name, "Name cannot be null").trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = value;
    }

    public abstract String getRole();
}
