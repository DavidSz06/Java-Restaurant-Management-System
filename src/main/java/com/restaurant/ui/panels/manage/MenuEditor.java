package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.model.menu.DrinkItem;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.ui.Ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menu items: food or drink, price, availability, and the recipe that the stock deduction uses. */
public class MenuEditor extends EditorPanel<MenuItem> {

    private final AppContext ctx;
    final JComboBox<String> type = new JComboBox<>(new String[]{"Food", "Drink"});
    final JTextField name = new JTextField();
    final JSpinner price = new JSpinner(new SpinnerNumberModel(10.0, 0.0, 10_000.0, 0.5));
    final JCheckBox flag = new JCheckBox("Vegetarian");
    final JCheckBox available = new JCheckBox("Can be ordered");
    final JTable recipeTable = Ui.readOnlyTable("Ingredient", "Per portion");
    private final JComboBox<String> ingredientBox = new JComboBox<>();
    private final JSpinner amount = new JSpinner(new SpinnerNumberModel(0.1, 0.01, 100.0, 0.05));
    private final List<Ingredient> ingredients = new ArrayList<>();
    final Map<String, Double> recipe = new LinkedHashMap<>();

    public MenuEditor(AppContext ctx) {
        super("Menu item", true, "Name", "Type", "Price", "Can be ordered", "Recipe");
        this.ctx = ctx;
        field("Type", type);
        field("Name", name);
        field("Price (without tax)", price);
        field("", flag);
        field("", available);
        type.addActionListener(e -> flag.setText(type.getSelectedIndex() == 0 ? "Vegetarian" : "Alcoholic"));

        JButton addLine = new JButton("Add / change");
        addLine.addActionListener(e -> addRecipeLine());
        JButton removeLine = new JButton("Remove");
        removeLine.addActionListener(e -> removeRecipeLine());
        JPanel lineRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        lineRow.add(ingredientBox);
        lineRow.add(amount);
        lineRow.add(addLine);
        lineRow.add(removeLine);
        JScrollPane recipeScroll = new JScrollPane(recipeTable);
        recipeScroll.setPreferredSize(new Dimension(360, 130));
        JPanel recipePanel = new JPanel(new BorderLayout(4, 4));
        recipePanel.setBorder(BorderFactory.createTitledBorder("Recipe"));
        recipePanel.add(recipeScroll, BorderLayout.CENTER);
        recipePanel.add(lineRow, BorderLayout.SOUTH);
        wide(recipePanel);
    }

    @Override
    protected List<MenuItem> load() {
        ingredients.clear();
        ingredients.addAll(ctx.management.getIngredients());
        ingredientBox.removeAllItems();
        for (Ingredient i : ingredients) {
            ingredientBox.addItem(i.getName() + " (" + i.getUnit() + ")");
        }
        return ctx.management.getMenuItems();
    }

    @Override
    protected Object[] row(MenuItem m) {
        return new Object[]{m.getName(), m instanceof FoodItem ? "Food" : "Drink", Ui.money(m.getPrice()),
                m.isAvailable() ? "yes" : "no", m.getRecipe().size() + " ingredients"};
    }

    @Override
    protected void showInForm(MenuItem m) {
        type.setSelectedIndex(m instanceof FoodItem ? 0 : 1);
        name.setText(m.getName());
        price.setValue(m.getPrice());
        if (m instanceof FoodItem f) {
            flag.setSelected(f.isVegetarian());
        } else if (m instanceof DrinkItem d) {
            flag.setSelected(d.isAlcoholic());
        }
        available.setSelected(m.isAvailable());
        recipe.clear();
        recipe.putAll(m.getRecipe());
        showRecipe();
    }

    @Override
    protected void clearForm() {
        type.setSelectedIndex(0);
        name.setText("");
        price.setValue(10.0);
        flag.setSelected(false);
        available.setSelected(true);
        recipe.clear();
        showRecipe();
    }

    @Override
    protected String saveForm(String id) throws Exception {
        return ctx.management.saveMenuItem(id, type.getSelectedIndex() == 0, name.getText(),
                (Double) price.getValue(), flag.isSelected(), available.isSelected(), recipe).getId();
    }

    @Override
    protected void deleteRecord(String id) throws Exception {
        ctx.management.deleteMenuItem(id);
    }

    /** Adds the chosen ingredient to the recipe, or changes its amount if it is already there. */
    private void addRecipeLine() {
        int i = ingredientBox.getSelectedIndex();
        if (i >= 0) {
            recipe.put(ingredients.get(i).getId(), (Double) amount.getValue());
            showRecipe();
        }
    }

    private void removeRecipeLine() {
        int row = recipeTable.getSelectedRow();
        if (row >= 0) {
            List<String> ids = new ArrayList<>(recipe.keySet());
            recipe.remove(ids.get(row));
            showRecipe();
        }
    }

    private void showRecipe() {
        Ui.model(recipeTable).setRowCount(0);
        for (String ingredientId : recipe.keySet()) {
            Ingredient ing = ctx.ingredientRepo.findById(ingredientId);
            String label = ing == null ? ingredientId : ing.getName();
            String unit = ing == null ? "" : " " + ing.getUnit();
            Ui.model(recipeTable).addRow(new Object[]{label, recipe.get(ingredientId) + unit});
        }
    }
}
