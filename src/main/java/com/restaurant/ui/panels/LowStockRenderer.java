package com.restaurant.ui.panels;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/**
 * Paints a warehouse row light red when its quantity is below the minimum.
 * The table's columns: 0 name, 1 quantity, 2 unit, 3 minimum.
 */
public class LowStockRenderer extends DefaultTableCellRenderer {

    public static final Color LOW_STOCK = new Color(255, 205, 210);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        Double quantity = (Double) table.getValueAt(row, 1);
        Double minimum = (Double) table.getValueAt(row,3);
        if (!isSelected) {
            if (quantity != null && minimum != null && quantity < minimum) {
                setBackground(LOW_STOCK);
            } else {
                setBackground(table.getBackground());
            }
        }

        return this;
    }
}
