package com.restaurant.model.user;

import com.restaurant.model.enums.Role;

public class Manager extends Staff {
    private double bonus;
    public Manager(String id, String name, String username, String passwordHash, double baseSalary, double bonus) {
        super(id, name, username, passwordHash, baseSalary);
        this.bonus = bonus;
    }

    @Override
    public double calculateMonthlySalary() {
        return getBaseSalary() + this.bonus;
    }

    @Override
    public Role getRole() {
        return Role.MANAGER;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }
}