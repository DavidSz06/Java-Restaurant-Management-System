package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.ui.MainFrame;
import com.restaurant.ui.Refreshable;
import com.restaurant.ui.Ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;

/** The floor plan: one button per table, coloured by its state. A click opens the table's order. */
public class TablesPanel extends JPanel implements Refreshable {

    private static final Color FREE = new Color(200, 230, 201);
    private static final Color RESERVED_SOON = new Color(255, 224, 178);
    private static final Color OCCUPIED = new Color(255, 205, 210);

    private final AppContext ctx;
    private final MainFrame main;
    final JPanel grid = new JPanel(new GridLayout(0, 3, Ui.GAP, Ui.GAP));

    public TablesPanel(AppContext ctx, MainFrame main) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.main = main;
        Ui.pad(this);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legend.add(swatch("Free", FREE));
        legend.add(swatch("Reserved within the hour", RESERVED_SOON));
        legend.add(swatch("Guests seated", OCCUPIED));

        add(grid, BorderLayout.CENTER);
        add(legend, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        grid.removeAll();
        LocalDateTime now = LocalDateTime.now();
        for (Table table : ctx.tables.getAll()) {
            String state;
            Color colour;
            if (table.getStatus() == TableStatus.OCCUPIED) {
                state = "Guests seated";
                colour = OCCUPIED;
            } else if (ctx.tables.isReservedSoon(table.getId(), now)) {
                state = "Reserved soon";
                colour = RESERVED_SOON;
            } else {
                state = "Free";
                colour = FREE;
            }
            JButton button = new JButton("<html><center><b>Table " + table.getNumber() + "</b><br>"
                    + table.getSeats() + " seats<br>" + state + "</center></html>");
            button.setBackground(colour);
            button.setOpaque(true);
            button.addActionListener(e -> main.openOrderFor(table.getId()));
            grid.add(button);
        }
        grid.revalidate();
        grid.repaint();
    }

    private JLabel swatch(String text, Color colour) {
        JLabel label = new JLabel("  " + text + "  ");
        label.setOpaque(true);
        label.setBackground(colour);
        return label;
    }
}
