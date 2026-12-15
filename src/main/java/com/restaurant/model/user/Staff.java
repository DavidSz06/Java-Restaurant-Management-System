package com.restaurant.model.user;
import com.restaurant.model.Identifiable;
import com.restaurant.model.enums.Role;

public abstract class Staff implements Identifiable {
    private String id;
    private String name;
    private String username;
    private String passwordHash;
    private double baseSalary;
    private boolean active;

    public Staff(String id, String name, String username, String passwordHash, double baseSalary) {
        this.name = name;
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.baseSalary = baseSalary;
        this.active = true;
    }

    public abstract double calculateMonthlySalary();
    public abstract Role getRole();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
