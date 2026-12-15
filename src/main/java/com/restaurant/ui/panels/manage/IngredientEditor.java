package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.model.warehouse.Ingredient;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.util.List;

/** Warehouse ingredients: name, unit, stock and minimum. */
public class IngredientEditor extends EditorPanel<Ingredient> {

    private final AppContext ctx;
    final JTextField name = new JTextField();
    final JTextField unit = new JTextField();
    final JSpinner quantity = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100_000.0, 0.5));
    final JSpinner minimum = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100_000.0, 0.5));

    public IngredientEditor(AppContext ctx) {
        super("Ingredient", true, "Name", "Quantity", "Unit", "Minimum");
        this.ctx = ctx;
        field("Name", name);
        field("Unit (kg, l, pcs …)", unit);
        field("In stock", quantity);
        field("Minimum", minimum);
    }

    @Override
    protected List<Ingredient> load() {
        return ctx.management.getIngredients();
    }

    @Override
    protected Object[] row(Ingredient i) {
        return new Object[]{i.getName(), i.getQuantity(), i.getUnit(), i.getMinQuantity()};
    }

    @Override
    protected void showInForm(Ingredient i) {
        name.setText(i.getName());
        unit.setText(i.getUnit());
        quantity.setValue(i.getQuantity());
        minimum.setValue(i.getMinQuantity());
    }

    @Override
    protected void clearForm() {
        name.setText("");
        unit.setText("kg");
        quantity.setValue(0.0);
        minimum.setValue(0.0);
    }

    @Override
    protected String saveForm(String id) throws Exception {
        return ctx.management.saveIngredient(id, name.getText(), unit.getText(), (Double) quantity.getValue(),
                (Double) minimum.getValue()).getId();
    }

    @Override
    protected void deleteRecord(String id) throws Exception {
        ctx.management.deleteIngredient(id);
    }
}
