package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.Date;
import java.util.Map;

/** The manager's day: revenue and how many of each item sold. Only paid orders count. */
public class ReportPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    final JTable table = Ui.readOnlyTable("Item", "Sold");
    private final JSpinner day = new JSpinner(new SpinnerDateModel());
    private final JLabel revenue = new JLabel();

    public ReportPanel(AppContext ctx) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        this.ctx = ctx;
        Ui.pad(this);
        day.setEditor(new JSpinner.DateEditor(day, "yyyy-MM-dd"));
        day.addChangeListener(e -> refresh());
        revenue.setFont(revenue.getFont().deriveFont(Font.BOLD, 16f));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Day:"));
        top.add(day);
        top.add(revenue);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        LocalDate date = Ui.toLocalDateTime((Date) day.getValue()).toLocalDate();
        revenue.setText("   Revenue: " + Ui.money(ctx.reports.revenueOn(date)));
        Map<String, Integer> counts = ctx.reports.itemCountsOn(date);
        Ui.model(table).setRowCount(0);
        for (String item : counts.keySet()) {
            Ui.model(table).addRow(new Object[]{item, counts.get(item)});
        }
    }
}
