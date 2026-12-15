package com.restaurant.ui.panels;

import com.restaurant.AppContext;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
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
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Taking an order for one table (menu -> cart -> "Place order"),
 * and below it the table's open orders with paying.
 */
public class OrderPanel extends JPanel implements Refreshable {

    private final AppContext ctx;

    final JComboBox<String> tableBox = new JComboBox<>();
    final JTable menuTable = Ui.readOnlyTable("Item", "Type", "Price");
    final JTable cartTable = Ui.readOnlyTable("Item", "Qty", "Notes", "Line total");
    private final JTable openTable = Ui.readOnlyTable("Order", "Status", "Items", "Subtotal");
    final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField notes = new JTextField(14);
    private final JSpinner discount = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
    private final JComboBox<PaymentMethod> method = new JComboBox<>(PaymentMethod.values());

    private final List<Table> tableList = new ArrayList<>();
    private final List<MenuItem> menu = new ArrayList<>();
    private final List<OrderItem> cart = new ArrayList<>();
    private final List<Order> openOrders = new ArrayList<>();

    public OrderPanel(AppContext ctx) {
        super(new BorderLayout(Ui.GAP, Ui.GAP));
        this.ctx = ctx;
        Ui.pad(this);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Table:"));
        top.add(tableBox);
        tableBox.addActionListener(e -> showOpenOrders());

        menuTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                quantity.setValue(1);
            }
        });
        JButton add = new JButton("Add to cart");
        add.addActionListener(e -> addToCart());
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRow.add(new JLabel("Qty"));
        addRow.add(quantity);
        addRow.add(new JLabel("Notes"));
        addRow.add(notes);
        addRow.add(add);
        JPanel menuSide = titled("Menu", new JScrollPane(menuTable), addRow);

        JButton remove = new JButton("Remove line");
        remove.addActionListener(e -> removeFromCart());
        JButton place = new JButton("Place order");
        place.addActionListener(e -> placeOrder());
        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cartButtons.add(remove);
        cartButtons.add(place);
        JPanel cartSide = titled("Cart", new JScrollPane(cartTable), cartButtons);

        JPanel middle = new JPanel(new GridLayout(1, 2, Ui.GAP, Ui.GAP));
        middle.add(menuSide);
        middle.add(cartSide);

        openTable.getColumnModel().getColumn(2).setPreferredWidth(450);
        JButton serve = new JButton("Serve selected");
        serve.addActionListener(e -> serve());
        JButton pay = new JButton("Pay selected order");
        pay.addActionListener(e -> pay());
        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        payRow.add(serve);
        payRow.add(new JLabel("Discount %"));
        payRow.add(discount);
        payRow.add(method);
        payRow.add(pay);
        JPanel bottom = titled("Open orders of this table", new JScrollPane(openTable), payRow);
        bottom.setPreferredSize(new java.awt.Dimension(0, 200));

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        String selectedId = selectedTableId();
        tableList.clear();
        tableList.addAll(ctx.tables.getAll());
        tableBox.removeAllItems();
        for (Table t : tableList) {
            tableBox.addItem("Table " + t.getNumber() + " (" + t.getSeats() + " seats)");
        }
        if (selectedId != null) {
            selectTableInBox(selectedId);
        }

        menu.clear();
        menu.addAll(ctx.orders.getMenu());
        Ui.model(menuTable).setRowCount(0);
        for (MenuItem item : menu) {
            String type = item instanceof FoodItem ? "Food" : "Drink";
            Ui.model(menuTable).addRow(new Object[]{item.getName(), type, Ui.money(item.getPrice())});
        }
        dropCartLinesNoLongerOnTheMenu();
        showOpenOrders();
    }

    /** The manager may have deleted or withdrawn an item while it was in the cart. */
    private void dropCartLinesNoLongerOnTheMenu() {
        List<OrderItem> keep = new ArrayList<>();
        for (OrderItem line : cart) {
            for (MenuItem item : menu) {
                if (item.getId().equals(line.getMenuItemId())) {
                    keep.add(line);
                    break;
                }
            }
        }
        cart.clear();
        cart.addAll(keep);
        showCart();
    }

    /** Called from the Tables tab. */
    public void selectTable(String tableId) {
        refresh();
        selectTableInBox(tableId);
    }

    private void selectTableInBox(String tableId) {
        for (int i = 0; i < tableList.size(); i++) {
            if (tableList.get(i).getId().equals(tableId)) {
                tableBox.setSelectedIndex(i);
            }
        }
    }

    private String selectedTableId() {
        int i = tableBox.getSelectedIndex();
        return i < 0 || i >= tableList.size() ? null : tableList.get(i).getId();
    }

    void addToCart() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item on the menu first.");
            return;
        }
        try {
            cart.add(ctx.orders.makeItem(menu.get(row).getId(), (Integer) quantity.getValue(), notes.getText()));
            notes.setText("");
            showCart();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row >= 0) {
            cart.remove(row);
            showCart();
        }
    }

    private void placeOrder() {
        String tableId = selectedTableId();
        if (tableId == null || cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose a table and add at least one item.");
            return;
        }
        try {
            Order order = ctx.orders.placeOrder(tableId, new ArrayList<>(cart));
            cart.clear();
            showCart();
            showOpenOrders();
            JOptionPane.showMessageDialog(this, "Order " + order.getId() + " went to the kitchen.");
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    /** The waiter brings a READY order to the table: READY -> SERVED (the service checks the status and role). */
    private void serve() {
        int row = openTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select the order to serve.");
            return;
        }
        try {
            ctx.orders.serve(openOrders.get(row).getId());
            showOpenOrders();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void pay() {
        int row = openTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select the order to pay.");
            return;
        }
        try {
            Bill bill = ctx.orders.pay(openOrders.get(row).getId(), (Integer) discount.getValue(),
                    (PaymentMethod) method.getSelectedItem());
            showOpenOrders();
            JOptionPane.showMessageDialog(this,
                    "Subtotal:  " + Ui.money(bill.getSubtotal())
                            + "\nTax:  " + Ui.money(bill.getTaxAmount())
                            + "\nDiscount:  " + (int) bill.getDiscountPercent() + "%"
                            + "\nTotal:  " + Ui.money(bill.getTotal())
                            + "\nPaid by " + bill.getMethod(),
                    "Bill", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    private void showCart() {
        Ui.model(cartTable).setRowCount(0);
        for (OrderItem item : cart) {
            Ui.model(cartTable).addRow(new Object[]{item.getName(), item.getQuantity(), item.getNotes(),
                    Ui.money(item.getLineTotal())});
        }
    }

    private void showOpenOrders() {
        openOrders.clear();
        Ui.model(openTable).setRowCount(0);
        String tableId = selectedTableId();
        if (tableId == null) {
            return;
        }
        openOrders.addAll(ctx.orders.getOpenOrdersForTable(tableId));
        for (Order order : openOrders) {
            Ui.model(openTable).addRow(new Object[]{order.getId(), order.getStatus(),
                    KitchenPanel.describeItems(order), Ui.money(order.getSubtotal())});
        }
    }

    private static JPanel titled(String title, java.awt.Component center, java.awt.Component south) {
        JPanel panel = new JPanel(new BorderLayout(Ui.GAP / 2, Ui.GAP / 2));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(center, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }
}
