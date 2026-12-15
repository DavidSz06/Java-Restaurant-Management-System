package com.restaurant.repository;

import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Manager;
import com.restaurant.model.user.Staff;
import com.restaurant.model.user.Waiter;

import java.nio.file.Path;

/**
 * staff.txt: ROLE;id;name;username;passwordHash;baseSalary;active;extra1[;extra2]
 *   MANAGER;S1;Anna;manager;9af1...;5000.0;true;1000.0          extra1 = bonus
 *   WAITER;S2;Bence;waiter;9af1...;3000.0;true;400.0            extra1 = monthlyTips
 *   CHEF;S3;Csaba;chef;9af1...;4000.0;true;10.0;25.0            extra1 = overtimeHours, extra2 = overtimeRate
 */
public class StaffRepository extends TextFileRepository<Staff> {
    public StaffRepository(Path file) {
        super(file);
    }

    @Override
    protected String toLine(Staff s) {
        String toLine = "";
        toLine = toLine + s.getRole() + ";" + s.getId() + ";" + s.getName() + ";" + s.getUsername()
                    + ";" + s.getPasswordHash() + ";" + s.getBaseSalary() + ";" +
                    s.isActive();
        if(s instanceof Manager m) {
            toLine += ";" + m.getBonus();
        } else if (s instanceof Waiter w) {
            toLine += ";" + w.getMonthlyTips();
        } else if (s instanceof Chef c) {
            toLine += ";" + c.getOvertimeHours() + ";" + c.getOvertimeRate();
        } else {
            throw new IllegalArgumentException("Unknown class");
        }

        return toLine;
    }

    @Override
    protected Staff fromLine(String[] f) {
        Staff staff;
        if (f[0].equals("MANAGER")) {
            staff = new Manager(f[1], f[2], f[3], f[4], Double.parseDouble(f[5]), Double.parseDouble(f[7]));
        } else if (f[0].equals("WAITER")) {
            staff = new Waiter(f[1], f[2], f[3], f[4], Double.parseDouble(f[5]), Double.parseDouble(f[7]));
        } else if (f[0].equals("CHEF")) {
            staff = new Chef(f[1], f[2], f[3], f[4], Double.parseDouble(f[5]), Double.parseDouble(f[7]),
                            Double.parseDouble(f[8]));
        } else {
            throw new IllegalArgumentException("Unknown role: " + f[0]);
        }

        staff.setActive(Boolean.parseBoolean(f[6]));
        return staff;
    }
}
