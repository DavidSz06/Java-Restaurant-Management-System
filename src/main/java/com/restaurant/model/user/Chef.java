package com.restaurant.model.user;

import com.restaurant.model.enums.Role;

public class Chef extends Staff {

    private double overtimeHours;
    private double overtimeRate;

    public Chef(String id, String name, String username, String passwordHash, double baseSalary, double overtimeHours, double overtimeRate) {

        super(id, name, username, passwordHash, baseSalary);

        this.overtimeHours = overtimeHours;
        this.overtimeRate = overtimeRate;
    }

    @Override
    public double calculateMonthlySalary() {
        return getBaseSalary() + (overtimeHours * overtimeRate);
    }

    @Override
    public Role getRole() {
        return Role.CHEF;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public double getOvertimeRate() {
        return overtimeRate;
    }

    public void setOvertimeRate(double overtimeRate) {
        this.overtimeRate = overtimeRate;
    }
}