package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.dining.Table;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Upcoming reservations, a form to book a table, and Seat / Cancel for the selected booking. */
public class ReservationPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AppContext ctx;
    final JTable table = Ui.readOnlyTable("Name", "Party", "Table", "From", "Until", "Status");
    private final JTextField name = new JTextField(14);
    private final JSpinner party = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
    private final JComboBox<String> tableBox = new JComboBox<>();
    private final JSpinner start = new JSpinner(new SpinnerDateModel());
    private final JSpinner duration = new JSpinner(new SpinnerNumberModel(120, 30, 300, 30));
    private final List<Table> tableList = new ArrayList<>();
    private final List<Reservation> shown = new ArrayList<>();

    public ReservationPanel(AppContext ctx) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        this.ctx = ctx;
        Ui.pad(this);
        start.setEditor(new JSpinner.DateEditor(start, "yyyy-MM-dd HH:mm"));
        start.setValue(Ui.toDate(LocalDateTime.now().plusHours(2).withMinute(0).withSecond(0).withNano(0)));

        JButton create = new JButton("Book");
        create.addActionListener(e -> create());
        JPanel form = new JPanel(new GridLayout(0, 2, Ui.GAP, Ui.GAP / 2));
        form.setBorder(BorderFactory.createTitledBorder("New reservation"));
        form.add(new JLabel("Customer name"));
        form.add(name);
        form.add(new JLabel("People"));
        form.add(party);
        form.add(new JLabel("Table"));
        form.add(tableBox);
        form.add(new JLabel("Start"));
        form.add(start);
        form.add(new JLabel("Duration (min)"));
        form.add(duration);
        form.add(new JLabel());
        form.add(create);
        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.add(form, BorderLayout.NORTH);

        JButton seat = new JButton("Seat guests");
        seat.addActionListener(e -> seat());
        JButton cancel = new JButton("Cancel booking");
        cancel.addActionListener(e -> cancel());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(seat);

        JPanel list = new JPanel(new BorderLayout());
        list.add(new JScrollPane(table), BorderLayout.CENTER);
        list.add(buttons, BorderLayout.SOUTH);

        add(list, BorderLayout.CENTER);
        add(formHolder, BorderLayout.EAST);
    }

    @Override
    public void refresh() {
        tableList.clear();
        tableList.addAll(ctx.tables.getAll());
        tableBox.removeAllItems();
        for (Table t : tableList) {
            tableBox.addItem("Table " + t.getNumber() + " (" + t.getSeats() + " seats)");
        }

        shown.clear();
        shown.addAll(ctx.reservations.getUpcoming());
        Ui.model(table).setRowCount(0);
        for (Reservation r : shown) {
            Table t = ctx.tableRepo.findById(r.getTableId());
            String tableName = t == null ? r.getTableId() : "Table " + t.getNumber();
            Ui.model(table).addRow(new Object[]{r.getCustomerName(), r.getPartySize(), tableName,
                    r.getStart().format(TIME), r.getEnd().format(TIME), r.getStatus()});
        }
    }

    private void create() {
        int i = tableBox.getSelectedIndex();
        if (i < 0) {
            return;
        }
        try {
            ctx.reservations.create(name.getText(), (Integer) party.getValue(), tableList.get(i).getId(),
                    Ui.toLocalDateTime((java.util.Date) start.getValue()).withSecond(0).withNano(0),
                    (Integer) duration.getValue());
            name.setText("");
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void seat() {
        Reservation r = selected();
        if (r == null) {
            return;
        }
        try {
            ctx.reservations.seat(r.getId());
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void cancel() {
        Reservation r = selected();
        if (r == null) {
            return;
        }
        try {
            ctx.reservations.cancel(r.getId());
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private Reservation selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a reservation first.");
            return null;
        }
        return shown.get(row);
    }
}
