package com.restaurant.ui.panels.manage;

import com.restaurant.AppContext;
import com.restaurant.model.enums.Role;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The Manage tab without a screen: the editors list the data and save what is typed into the form. */
class ManagePanelTest {

    @TempDir
    Path dir;
    AppContext ctx;
    ManagePanel panel;

    @BeforeAll
    static void noScreen() {
        System.setProperty("java.awt.headless", "true");
    }

    @BeforeEach
    void setUp() throws Exception {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
        ctx.auth.login("manager", "1234");
        panel = new ManagePanel(ctx);
    }

    @Test
    void everyEditorListsTheSeededData() {
        panel.staff.refresh();
        panel.menu.refresh();
        panel.tables.refresh();
        panel.ingredients.refresh();
        assertEquals(3, panel.staff.table.getRowCount());
        assertEquals(9, panel.menu.table.getRowCount());
        assertEquals(6, panel.tables.table.getRowCount());
        assertEquals(8, panel.ingredients.table.getRowCount());
    }

    @Test
    void selectingAStaffRowFillsTheForm() {
        panel.staff.refresh();
        panel.staff.table.setRowSelectionInterval(1, 1);
        assertEquals("Bence Tóth", panel.staff.name.getText());
        assertEquals(Role.WAITER, panel.staff.role.getSelectedItem());
        assertEquals(400.0, panel.staff.extra1.getValue());
    }

    @Test
    void newMenuItemWithRecipeIsSavedFromTheForm() throws Exception {
        panel.menu.refresh();
        panel.menu.name.setText("Lemon tea");
        panel.menu.type.setSelectedIndex(1);
        panel.menu.price.setValue(6.5);
        panel.menu.recipe.put("I8", 1.0);
        String id = panel.menu.saveForm(null);
        MenuItem saved = ctx.menuRepo.findById(id);
        assertEquals("Lemon tea", saved.getName());
        assertEquals(1.0, saved.getRecipe().get("I8"), 0.001);
    }

    @Test
    void newTableGetsTheNextNumber() throws Exception {
        panel.tables.refresh();
        assertEquals(7, panel.tables.number.getValue());
        panel.tables.saveForm(null);
        assertEquals(7, ctx.tableRepo.findAll().size());
    }
}
