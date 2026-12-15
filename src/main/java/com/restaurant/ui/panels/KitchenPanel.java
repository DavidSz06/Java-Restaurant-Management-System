package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Table;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** The kitchen's queue: open orders, oldest first, and a button to move one to its next status. */
public class KitchenPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    final JTable table = Ui.readOnlyTable("Order", "Table", "Items", "Status", "Waiting (min)");
    private final List<Order> shown = new ArrayList<>();

    public KitchenPanel(AppContext ctx) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        this.ctx = ctx;
        Ui.pad(this);
        table.getColumnModel().getColumn(2).setPreferredWidth(420);

        JButton next = new JButton("Next status");
        next.addActionListener(e -> advance());
        JButton reload = new JButton("Refresh");
        reload.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(reload);
        buttons.add(next);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        shown.clear();
        shown.addAll(ctx.orders.getOpenOrders());
        Ui.model(table).setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        for (Order order : shown) {
            Table t = ctx.tableRepo.findById(order.getTableId());
            String tableName = t == null ? order.getTableId() : "Table " + t.getNumber();
            long waiting = Duration.between(order.getCreatedAt(), now).toMinutes();
            Ui.model(table).addRow(new Object[]{order.getId(), tableName, describeItems(order), order.getStatus(), waiting});
        }
    }

    private void advance() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return;
        }
        try {
            ctx.orders.advanceStatus(shown.get(row).getId());
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    /** "2x Tomato soup (no onion), 1x Beer": what the cook reads. */
    static String describeItems(Order order) {
        String text = "";
        for (OrderItem item : order.getItems()) {
            if (!text.isEmpty()) {
                text += ", ";
            }
            text += item.getQuantity() + "x " + item.getName();
            if (!item.getNotes().isEmpty()) {
                text += " (" + item.getNotes() + ")";
            }
        }
        return text;
    }
}
