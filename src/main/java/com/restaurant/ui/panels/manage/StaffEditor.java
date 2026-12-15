package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.model.enums.Role;
import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Manager;
import com.restaurant.model.user.Staff;
import com.restaurant.model.user.Waiter;
import com.restaurant.ui.Ui;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.util.List;

/** Staff members: add, edit, set a new password, deactivate. */
public class StaffEditor extends EditorPanel<Staff> {

    private final AppContext ctx;
    final JTextField name = new JTextField();
    final JTextField username = new JTextField();
    final JPasswordField password = new JPasswordField();
    final JComboBox<Role> role = new JComboBox<>(Role.values());
    final JSpinner baseSalary = money();
    final JSpinner extra1 = money();
    final JSpinner extra2 = money();
    final JCheckBox active = new JCheckBox("Can log in");
    private final JLabel extra1Label;
    private final JLabel extra2Label;

    public StaffEditor(AppContext ctx) {
        super("Staff member", false, "Name", "Username", "Role", "Base salary", "Monthly salary", "Active");
        this.ctx = ctx;
        field("Name", name);
        field("Username", username);
        field("New password", password);
        field("Role", role);
        field("Base salary", baseSalary);
        extra1Label = field("Bonus", extra1);
        extra2Label = field("Overtime rate", extra2);
        field("", active);
        role.addActionListener(e -> showExtraFields());
        showExtraFields();
    }

    @Override
    protected List<Staff> load() {
        return ctx.management.getStaff();
    }

    @Override
    protected Object[] row(Staff s) {
        return new Object[]{s.getName(), s.getUsername(), s.getRole(), Ui.money(s.getBaseSalary()),
                Ui.money(s.calculateMonthlySalary()), s.isActive() ? "yes" : "no"};
    }

    @Override
    protected void showInForm(Staff s) {
        name.setText(s.getName());
        username.setText(s.getUsername());
        password.setText("");
        role.setSelectedItem(s.getRole());
        baseSalary.setValue(s.getBaseSalary());
        extra2.setValue(0.0);
        if (s instanceof Manager m) {
            extra1.setValue(m.getBonus());
        } else if (s instanceof Waiter w) {
            extra1.setValue(w.getMonthlyTips());
        } else if (s instanceof Chef c) {
            extra1.setValue(c.getOvertimeHours());
            extra2.setValue(c.getOvertimeRate());
        }
        active.setSelected(s.isActive());
    }

    @Override
    protected void clearForm() {
        name.setText("");
        username.setText("");
        password.setText("");
        role.setSelectedItem(Role.WAITER);
        baseSalary.setValue(3000.0);
        extra1.setValue(0.0);
        extra2.setValue(0.0);
        active.setSelected(true);
    }

    @Override
    protected String saveForm(String id) throws Exception {
        return ctx.management.saveStaff(id, (Role) role.getSelectedItem(), name.getText(), username.getText(),
                new String(password.getPassword()), (Double) baseSalary.getValue(), (Double) extra1.getValue(),
                (Double) extra2.getValue(), active.isSelected()).getId();
    }

    @Override
    protected void deleteRecord(String id) {
        throw new UnsupportedOperationException("Staff members are deactivated, not deleted");
    }

    /** The extra salary fields mean something different for every role. */
    private void showExtraFields() {
        Role r = (Role) role.getSelectedItem();
        if (r == Role.MANAGER) {
            extra1Label.setText("Bonus");
        } else if (r == Role.WAITER) {
            extra1Label.setText("Monthly tips");
        } else {
            extra1Label.setText("Overtime hours");
        }
        extra2.setEnabled(r == Role.CHEF);
        extra2Label.setEnabled(r == Role.CHEF);
    }

    private static JSpinner money() {
        return new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1_000_000.0, 50.0));
    }
}
