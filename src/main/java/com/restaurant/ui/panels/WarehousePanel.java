package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Stock levels; rows under their minimum are red. The chef restocks the selected ingredient. */
public class WarehousePanel extends JPanel implements Refreshable {

    static final String[] COLUMNS = {"Ingredient", "Quantity", "Unit", "Minimum"};

    private final AppContext ctx;
    final JTable table = Ui.readOnlyTable(COLUMNS);
    private final JSpinner amount = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 1000.0, 0.5));
    private final List<Ingredient> shown = new ArrayList<>();

    public WarehousePanel(AppContext ctx) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        this.ctx = ctx;
        Ui.pad(this);
        table.setDefaultRenderer(Object.class, new LowStockRenderer());

        JButton restock = new JButton("Restock selected");
        restock.addActionListener(e -> restock());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(new JLabel("Amount"));
        bottom.add(amount);
        bottom.add(restock);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        shown.clear();
        shown.addAll(ctx.inventory.getAll());
        Ui.model(table).setDataVector(buildRows(shown), COLUMNS);
    }

    /** One row per ingredient, in the order of COLUMNS: name, quantity, unit, minimum. */
    Object[][] buildRows(List<Ingredient> ingredients) {
        Object[][] rows = new Object[ingredients.size()][COLUMNS.length];
        for(int i = 0; i< ingredients.size(); i++) {
            Ingredient ing = ingredients.get(i);
            rows[i][0] = ing.getName();
            rows[i][1] = ing.getQuantity();
            rows[i][2] = ing.getUnit();
            rows[i][3] = ing.getMinQuantity();
        }

        return rows;
    }

    private void restock() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an ingredient first.");
            return;
        }
        try {
            ctx.inventory.restock(shown.get(row).getId(), (Double) amount.getValue());
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }
}
