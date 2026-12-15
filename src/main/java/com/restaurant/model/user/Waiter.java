package com.restaurant.model.user;

import com.restaurant.model.enums.Role;

public class Waiter extends Staff {
    private double monthlyTips;
    public Waiter(String id, String name, String username, String passwordHash, double baseSalary, double monthlyTips) {
        super(id, name, username, passwordHash, baseSalary);
        this.monthlyTips = monthlyTips;
    }

    @Override
    public double calculateMonthlySalary() {
        return getBaseSalary() + this.monthlyTips;
    }

    @Override
    public Role getRole() {
        return Role.WAITER;
    }

    public double getMonthlyTips() {
        return monthlyTips;
    }

    public void setMonthlyTips(double monthlyTips) {
        this.monthlyTips = monthlyTips;
    }
}
