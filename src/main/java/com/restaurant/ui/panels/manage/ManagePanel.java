package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.ui.Refreshable;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;

/** The manager's Manage tab: one editor each for staff, menu, tables and warehouse. */
public class ManagePanel extends JPanel implements Refreshable {

    final StaffEditor staff;
    final MenuEditor menu;
    final TableEditor tables;
    final IngredientEditor ingredients;
    private final JTabbedPane tabs = new JTabbedPane();

    public ManagePanel(AppContext ctx) {
        super(new BorderLayout());
        staff = new StaffEditor(ctx);
        menu = new MenuEditor(ctx);
        tables = new TableEditor(ctx);
        ingredients = new IngredientEditor(ctx);
        tabs.addTab("Staff", staff);
        tabs.addTab("Menu", menu);
        tabs.addTab("Tables", tables);
        tabs.addTab("Warehouse", ingredients);
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Component tab = tabs.getSelectedComponent();
        if (tab instanceof Refreshable) {
            ((Refreshable) tab).refresh();
        }
    }
}
