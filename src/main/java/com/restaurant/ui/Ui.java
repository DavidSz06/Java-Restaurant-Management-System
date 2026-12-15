package com.restaurant.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/** Small helpers every panel uses, so each one is written once. */
public class Ui {

    public static final int GAP = 10;

    /** Every service error ends up here: the user sees the exception's own message. */
    public static void showError(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Cannot do that", JOptionPane.ERROR_MESSAGE);
    }

    /** A JTable the user can select rows in but cannot type into. */
    public static JTable readOnlyTable(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    public static DefaultTableModel model(JTable table) {
        return (DefaultTableModel) table.getModel();
    }

    public static void pad(JComponent c) {
        c.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
    }

    /** Every price and total on screen is in this currency; change it here only. */
    public static final String CURRENCY = "RON";

    /** 28.69 -> "28.69 RON" */
    public static String money(double amount) {
        return String.format("%.2f %s", amount, CURRENCY);
    }

    /** JSpinner date models work with the old java.util.Date; the services use LocalDateTime. */
    public static LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static Date toDate(LocalDateTime time) {
        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }
}
