package com.restaurant.ui.panels.manage;

import com.restaurant.model.Identifiable;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * One master-data editor: the records in a table on the left, a form on the right, and New / Save / Delete.
 * Selecting a row loads it into the form. Subclasses only say what the records are and how the form maps to
 * them (template method, like TextFileRepository).
 */
public abstract class EditorPanel<T extends Identifiable> extends JPanel implements Refreshable {

    final JTable table;
    private final JPanel form = new JPanel(new GridBagLayout());
    private final List<T> shown = new ArrayList<>();
    private int formRows = 0;
    String selectedId;

    protected EditorPanel(String what, boolean deletable, String... columns) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        Ui.pad(this);
        table = Ui.readOnlyTable(columns);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < shown.size()) {
                selectedId = shown.get(row).getId();
                showInForm(shown.get(row));
            }
        });

        JButton newButton = new JButton("New");
        newButton.addActionListener(e -> startNew());
        JButton save = new JButton("Save");
        save.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(newButton);
        buttons.add(save);
        if (deletable) {
            JButton delete = new JButton("Delete");
            delete.addActionListener(e -> delete(what));
            buttons.add(delete);
        }

        JPanel side = new JPanel(new BorderLayout());
        side.setBorder(BorderFactory.createTitledBorder(what));
        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.add(form, BorderLayout.NORTH);
        side.add(formHolder, BorderLayout.CENTER);
        side.add(buttons, BorderLayout.SOUTH);
        side.setPreferredSize(new java.awt.Dimension(400, 0));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
    }

    /** The records to list, already sorted. */
    protected abstract List<T> load();

    /** One table row for a record. */
    protected abstract Object[] row(T item);

    protected abstract void showInForm(T item);

    protected abstract void clearForm();

    /** Saves the form (id null = new record) and returns the id of the saved record. */
    protected abstract String saveForm(String id) throws Exception;

    protected abstract void deleteRecord(String id) throws Exception;

    /** Adds a labelled field to the form. */
    protected JLabel field(String label, JComponent input) {
        JLabel l = new JLabel(label);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = formRows++;
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(input, c);
        return l;
    }

    /** Adds a component that spans the whole form width (e.g. the recipe editor). */
    protected void wide(JComponent component) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = formRows++;
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(6, 4, 3, 4);
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        form.add(component, c);
    }

    @Override
    public void refresh() {
        shown.clear();
        shown.addAll(load());
        Ui.model(table).setRowCount(0);
        int reselect = -1;
        for (int i = 0; i < shown.size(); i++) {
            Ui.model(table).addRow(row(shown.get(i)));
            if (shown.get(i).getId().equals(selectedId)) {
                reselect = i;
            }
        }
        if (reselect >= 0) {
            table.setRowSelectionInterval(reselect, reselect);
            showInForm(shown.get(reselect));
        } else {
            startNew();
        }
    }

    private void startNew() {
        table.clearSelection();
        selectedId = null;
        clearForm();
    }

    private void save() {
        try {
            selectedId = saveForm(selectedId);
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void delete(String what) {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete the selected " + what.toLowerCase() + "?",
                "Delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            deleteRecord(selectedId);
            selectedId = null;
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }
}
