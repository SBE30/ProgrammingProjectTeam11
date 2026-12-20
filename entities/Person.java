package entities;

import enums.Role;
import java.util.UUID;

public abstract class Person {
    protected UUID id;
    protected String name;
    protected String email;
    protected String password;
    protected String phone;
    protected final Role role;
    

    public Person(String name, String email, String phone, Role role, String password) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.password = password;
    }

    public Role getRole() { return role; }
    public String getName() { return name; }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean checkPassword(String input) {
        return password != null && password.equals(input);
    }
    public String getPassword() { return password; }

    // Used when restoring a saved record.
    public void restoreIdentity(UUID id, String password) {
        if (id == null || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Invalid saved identity.");
        }
        this.id = id;
        this.password = password;
    }
}