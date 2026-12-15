package com.restaurant.ui;

import com.restaurant.AppContext;
import com.restaurant.model.enums.Role;
import com.restaurant.model.user.Staff;
import com.restaurant.ui.panels.KitchenPanel;
import com.restaurant.ui.panels.OrderPanel;
import com.restaurant.ui.panels.ReportPanel;
import com.restaurant.ui.panels.ReservationPanel;
import com.restaurant.ui.panels.TablesPanel;
import com.restaurant.ui.panels.WarehousePanel;
import com.restaurant.ui.panels.manage.ManagePanel;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;

/**
 * The main window after login: a header with the user and a Logout button, and one tab per job.
 * Which tabs appear depends on the role; the services check the role again on every action.
 */
public class MainFrame extends JFrame {

    private final AppContext ctx;
    private final JTabbedPane tabs = new JTabbedPane();
    private OrderPanel orderPanel;

    public MainFrame(AppContext ctx) {
        super("Restaurant (" + ctx.storageName + ")");
        this.ctx = ctx;
        Staff user = ctx.auth.getCurrentUser();
        Role role = user.getRole();
        boolean manager = role == Role.MANAGER;
        boolean waiterWork = manager || role == Role.WAITER;
        boolean chefWork = manager || role == Role.CHEF;

        if (waiterWork) {
            tabs.addTab("Tables", new TablesPanel(ctx, this));
            orderPanel = new OrderPanel(ctx);
            tabs.addTab("Order", orderPanel);
        }
        if (chefWork) {
            tabs.addTab("Kitchen", new KitchenPanel(ctx));
            tabs.addTab("Warehouse", new WarehousePanel(ctx));
        }
        if (waiterWork) {
            tabs.addTab("Reservations", new ReservationPanel(ctx));
        }
        if (manager) {
            tabs.addTab("Report", new ReportPanel(ctx));
            tabs.addTab("Manage", new ManagePanel(ctx));
        }
        tabs.addChangeListener(e -> refreshSelectedTab());

        JLabel who = new JLabel(user.getName() + "  ·  " + role);
        who.setFont(who.getFont().deriveFont(Font.BOLD, 14f));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> logout());
        JPanel header = new JPanel(new BorderLayout());
        Ui.pad(header);
        header.add(who, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        refreshSelectedTab();
    }

    /** Called by the Tables tab: jump to the Order tab with that table selected. */
    public void openOrderFor(String tableId) {
        if (orderPanel == null) {
            return;
        }
        orderPanel.selectTable(tableId);
        tabs.setSelectedComponent(orderPanel);
    }

    private void refreshSelectedTab() {
        Component tab = tabs.getSelectedComponent();
        if (tab instanceof Refreshable) {
            ((Refreshable) tab).refresh();
        }
    }

    private void logout() {
        ctx.auth.logout();
        new LoginFrame(ctx).setVisible(true);
        dispose();
    }
}
