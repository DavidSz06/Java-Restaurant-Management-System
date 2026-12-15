package com.restaurant.service;

import com.restaurant.exception.InsufficientStockException;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentMethod;
import com.restaurant.model.enums.Role;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Bill;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.Repository;
import com.restaurant.repository.TextFileRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** An order's whole life: taking it, the kitchen statuses, paying it. */
public class OrderService {
    public static final double MIN_DISCOUNT = 0;
    public static final double MAX_DISCOUNT = 100;

    private final Repository<Order> orderRepo;
    private final Repository<MenuItem> menuRepo;
    private final Repository<Ingredient> ingredientRepo;
    private final TableService tables;
    private final AuthService auth;

    public OrderService(Repository<Order> orderRepo, Repository<MenuItem> menuRepo,
                        Repository<Ingredient> ingredientRepo, TableService tables, AuthService auth) {
        this.orderRepo = orderRepo;
        this.menuRepo = menuRepo;
        this.ingredientRepo = ingredientRepo;
        this.tables = tables;
        this.auth = auth;
    }

    /** The items guests can order now, alphabetically (MenuItem is Comparable by name). */
    public List<MenuItem> getMenu() {
        List<MenuItem> menu = new ArrayList<>();
        for (MenuItem item : menuRepo.findAll()) {
            if (item.isAvailable()) {
                menu.add(item);
            }
        }
        Collections.sort(menu);
        return menu;
    }

    /** One order line. Name, price and tax rate are copied now, so a later price change cannot alter old bills. */
    public OrderItem makeItem(String menuItemId, int quantity, String notes) {
        MenuItem menuItem = menuRepo.findById(menuItemId);
        if (menuItem == null) {
            throw new IllegalArgumentException("No menu item " + menuItemId);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("The quantity must be at least 1");
        }
        String cleanNotes = notes == null ? "" : TextFileRepository.checkText(notes);
        return new OrderItem(menuItem.getId(), menuItem.getName(), menuItem.getPrice(),
                menuItem.getApplicableTaxRate(), quantity, cleanNotes);
    }

    public Order placeOrder(String tableId, List<OrderItem> items)
            throws InsufficientStockException, UnauthorizedActionException {
        auth.require(Role.WAITER);
        Map<String, Double> needed = new HashMap<>();
        for(OrderItem item : items) {
            MenuItem menuItem = menuRepo.findById(item.getMenuItemId());
            Map<String,Double> recipe = menuItem.getRecipe();
            for(String ingredientId : recipe.keySet()) {
                double perPortion = recipe.get(ingredientId);
                double amount = perPortion * item.getQuantity();
                if(!needed.containsKey(ingredientId)) {
                    needed.put(ingredientId, amount);
                }
                else {
                    needed.put(ingredientId, needed.get(ingredientId) + amount);
                }
            }
        }

        for (String ingredientId : needed.keySet()) {
            Ingredient ingredient = ingredientRepo.findById(ingredientId);
            if(ingredient.getQuantity() < needed.get(ingredientId)) {
                throw new InsufficientStockException("Not enough " + ingredient.getName());
            }
        }

        for(String ingredientId : needed.keySet()) {
            Ingredient ingredient = ingredientRepo.findById(ingredientId);
            ingredient.removeStock(needed.get(ingredientId));
            ingredientRepo.save(ingredient);
        }

        Order ord = new Order(orderRepo.nextId("O"), tableId, auth.getCurrentUser().getId(), LocalDateTime.now(), OrderStatus.PENDING);
        for (OrderItem item : items) {
            ord.addItem(item);
        }
        tables.seat(tableId);
        orderRepo.save(ord);
        return ord;
    }

    /** Kitchen flow: PENDING -> PREPARING -> READY (chef), READY -> SERVED (waiter). */
    public void advanceStatus(String orderId) throws UnauthorizedActionException {
        Order order = find(orderId);
        switch(order.getStatus()) {
            case PENDING -> {
                auth.require(Role.CHEF);
                order.setStatus(OrderStatus.PREPARING);
                orderRepo.save(order);
            }
            case PREPARING -> {
                auth.require(Role.CHEF);
                order.setStatus(OrderStatus.READY);
                orderRepo.save(order);
            }
            case READY -> {
                auth.require(Role.WAITER);
                order.setStatus(OrderStatus.SERVED);
                orderRepo.save(order);
            }
            default -> throw new IllegalStateException("Order " + orderId + " cannot move on from " + order.getStatus());
        }
    }

    /** The waiter brings a ready order to the table: only READY becomes SERVED, whoever presses the button. */
    public void serve(String orderId) throws UnauthorizedActionException {
        Order order = find(orderId);
        auth.require(Role.WAITER);
        if (order.getStatus() != OrderStatus.READY) {
            throw new IllegalStateException("Only ready orders can be served (this one is " + order.getStatus() + ")");
        }
        order.setStatus(OrderStatus.SERVED);
        orderRepo.save(order);
    }

    public Bill pay(String orderId, double discountPercent, PaymentMethod method) throws UnauthorizedActionException {
        Order order = find(orderId);
        auth.require(Role.WAITER);
        if(!order.getStatus().equals(OrderStatus.SERVED)) throw new IllegalStateException("Only served orders can be paid");
        if(discountPercent > MAX_DISCOUNT || discountPercent < MIN_DISCOUNT) throw new IllegalArgumentException("The discount must be between 0 and 100");
        Bill bill = Bill.create(order, discountPercent, method, LocalDateTime.now());
        order.setBill(bill);
        order.setStatus(OrderStatus.PAID);
        orderRepo.save(order);
        if(getOpenOrdersForTable(order.getTableId()).isEmpty()) {
            tables.free(order.getTableId());
        }

        return bill;
    }

    /** Orders not yet PAID or CANCELLED, oldest first: the kitchen's queue. */
    public List<Order> getOpenOrders() {
        List<Order> open = new ArrayList<>();
        for (Order order : orderRepo.findAll()) {
            if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.CANCELLED) {
                open.add(order);
            }
        }
        Collections.sort(open, new Comparator<Order>() {
            @Override
            public int compare(Order a, Order b) {
                return a.getCreatedAt().compareTo(b.getCreatedAt());
            }
        });
        return open;
    }

    public List<Order> getOpenOrdersForTable(String tableId) {
        List<Order> result = new ArrayList<>();
        for (Order order : getOpenOrders()) {
            if (order.getTableId().equals(tableId)) {
                result.add(order);
            }
        }
        return result;
    }

    private Order find(String orderId) {
        Order order = orderRepo.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("No order " + orderId);
        }
        return order;
    }
}
