package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Component;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Builds every panel without a screen (headless) and checks what it would show. */
class PanelsTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeAll
    static void noScreen() {
        System.setProperty("java.awt.headless", "true");
    }

    @BeforeEach
    void setUp() throws Exception {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
        ctx.auth.login("manager", "1234");
    }

    @Test
    void tablesPanelShowsOneButtonPerTable() {
        TablesPanel panel = new TablesPanel(ctx, null);
        panel.refresh();
        int buttons = 0;
        for (Component c : panel.grid.getComponents()) {
            if (c instanceof JButton) {
                buttons++;
            }
        }
        assertEquals(6, buttons);
    }

    @Test
    void warehouseShowsEveryIngredientSortedByName() {
        WarehousePanel panel = new WarehousePanel(ctx);
        panel.refresh();
        assertEquals(8, panel.table.getRowCount());
        assertEquals("Beef", panel.table.getValueAt(0, 0));
        assertEquals(8.0, panel.table.getValueAt(0, 1));
        assertEquals("kg", panel.table.getValueAt(0, 2));
        assertEquals(2.0, panel.table.getValueAt(0, 3));
    }

    @Test
    void lowStockRowIsRedOthersAreNot() {
        WarehousePanel panel = new WarehousePanel(ctx);
        panel.refresh();
        int flour = rowOf(panel, "Flour");
        int beef = rowOf(panel, "Beef");
        assertEquals(LowStockRenderer.LOW_STOCK, background(panel, flour));
        assertNotEquals(LowStockRenderer.LOW_STOCK, background(panel, beef));
    }

    @Test
    void choosingAnotherMenuItemResetsTheQuantity() {
        OrderPanel order = new OrderPanel(ctx);
        order.refresh();
        order.menuTable.setRowSelectionInterval(0, 0);
        order.quantity.setValue(3);
        order.menuTable.setRowSelectionInterval(1, 1);
        assertEquals(1, order.quantity.getValue());
    }

    @Test
    void deletedMenuItemLeavesTheCart() throws Exception {
        OrderPanel order = new OrderPanel(ctx);
        order.refresh();
        order.menuTable.setRowSelectionInterval(0, 0);
        order.addToCart();
        assertEquals(1, order.cartTable.getRowCount());
        ctx.management.deleteMenuItem("M3");
        order.refresh();
        assertEquals(0, order.cartTable.getRowCount());
    }

    @Test
    void otherPanelsLoadTheSeededData() {
        OrderPanel order = new OrderPanel(ctx);
        order.refresh();
        assertEquals(9, order.menuTable.getRowCount());
        assertEquals(6, order.tableBox.getItemCount());

        KitchenPanel kitchen = new KitchenPanel(ctx);
        kitchen.refresh();
        assertEquals(0, kitchen.table.getRowCount());

        ReservationPanel reservations = new ReservationPanel(ctx);
        reservations.refresh();
        assertEquals(0, reservations.table.getRowCount());

        ReportPanel report = new ReportPanel(ctx);
        report.refresh();
        assertEquals(0, report.table.getRowCount());
    }

    private int rowOf(WarehousePanel panel, String name) {
        for (int row = 0; row < panel.table.getRowCount(); row++) {
            if (name.equals(panel.table.getValueAt(row, 0))) {
                return row;
            }
        }
        throw new AssertionError(name + " is not in the warehouse table");
    }

    private Color background(WarehousePanel panel, int row) {
        Component cell = panel.table.getCellRenderer(row, 0)
                .getTableCellRendererComponent(panel.table, panel.table.getValueAt(row, 0), false, false, row, 0);
        return cell.getBackground();
    }
}
