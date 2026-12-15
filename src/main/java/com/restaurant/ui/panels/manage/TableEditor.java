package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Table;

import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.util.List;

/** Tables of the restaurant: number and seats. */
public class TableEditor extends EditorPanel<Table> {

    private final AppContext ctx;
    final JSpinner number = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    final JSpinner seats = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));

    public TableEditor(AppContext ctx) {
        super("Table", true, "Number", "Seats", "Status");
        this.ctx = ctx;
        field("Table number", number);
        field("Seats", seats);
    }

    @Override
    protected List<Table> load() {
        return ctx.management.getTables();
    }

    @Override
    protected Object[] row(Table t) {
        return new Object[]{t.getNumber(), t.getSeats(), t.getStatus()};
    }

    @Override
    protected void showInForm(Table t) {
        number.setValue(t.getNumber());
        seats.setValue(t.getSeats());
    }

    @Override
    protected void clearForm() {
        int highest = 0;
        for (Table t : ctx.management.getTables()) {
            highest = Math.max(highest, t.getNumber());
        }
        number.setValue(highest + 1);
        seats.setValue(4);
    }

    @Override
    protected String saveForm(String id) throws Exception {
        return ctx.management.saveTable(id, (Integer) number.getValue(), (Integer) seats.getValue()).getId();
    }

    @Override
    protected void deleteRecord(String id) throws Exception {
        ctx.management.deleteTable(id);
    }
}
