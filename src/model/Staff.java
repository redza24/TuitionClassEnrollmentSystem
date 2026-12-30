package model;

public class Staff extends User {
    private String staffID;
    private String role;

    public Staff(String username, String password, String staffID, String role) {
        super(username, password);
        this.staffID = staffID;
        this.role = role;
    }

    // Staff usernames are not case sensitive; the password is
    @Override
    public boolean login(String username, String password) {
        return this.username.equalsIgnoreCase(username) && this.password.equals(password);
    }

    public String getStaffID() {
        return staffID;
    }

    public void setStaffID(String staffID) {
        this.staffID = staffID;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}