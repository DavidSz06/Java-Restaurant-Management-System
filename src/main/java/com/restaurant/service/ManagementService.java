package com.restaurant.service;

import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.dining.Reservation;
import com.restaurant.model.dining.Table;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.model.enums.Role;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.model.menu.DrinkItem;
import com.restaurant.model.menu.FoodItem;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Order;
import com.restaurant.model.user.Chef;
import com.restaurant.model.user.Manager;
import com.restaurant.model.user.Staff;
import com.restaurant.model.user.Waiter;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.Repository;
import com.restaurant.repository.TextFileRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The manager's master data: staff, menu, tables and ingredients. Every change needs the MANAGER role.
 * A save with id null creates a new record; with an existing id it replaces that record.
 */
public class ManagementService {

    private final Repository<Staff> staffRepo;
    private final Repository<MenuItem> menuRepo;
    private final Repository<Ingredient> ingredientRepo;
    private final Repository<Table> tableRepo;
    private final Repository<Reservation> reservationRepo;
    private final Repository<Order> orderRepo;
    private final AuthService auth;

    public ManagementService(Repository<Staff> staffRepo, Repository<MenuItem> menuRepo,
                             Repository<Ingredient> ingredientRepo, Repository<Table> tableRepo,
                             Repository<Reservation> reservationRepo, Repository<Order> orderRepo, AuthService auth) {
        this.staffRepo = staffRepo;
        this.menuRepo = menuRepo;
        this.ingredientRepo = ingredientRepo;
        this.tableRepo = tableRepo;
        this.reservationRepo = reservationRepo;
        this.orderRepo = orderRepo;
        this.auth = auth;
    }

    /**
     * Creates or edits a staff member. extra1 is the bonus, the monthly tips or the overtime hours,
     * extra2 the overtime rate (chef only). An empty password keeps the old one.
     * Staff are never deleted, only deactivated, because orders refer to their waiter.
     */
    public Staff saveStaff(String id, Role role, String name, String username, String password,
                           double baseSalary, double extra1, double extra2, boolean active)
            throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        String cleanName = required(name, "Name");
        String cleanUser = required(username, "Username");
        if (baseSalary < 0 || extra1 < 0 || extra2 < 0) {
            throw new IllegalArgumentException("Salaries and amounts cannot be negative");
        }
        for (Staff other : staffRepo.findAll()) {
            if (other.getUsername().equals(cleanUser) && !other.getId().equals(id)) {
                throw new IllegalArgumentException("The username " + cleanUser + " is already taken");
            }
        }
        Staff old = id == null ? null : staffRepo.findById(id);
        if (id != null && old == null) {
            throw new IllegalArgumentException("No staff member " + id);
        }
        Staff me = auth.getCurrentUser();
        if (old != null && old.getId().equals(me.getId()) && (!active || role != old.getRole())) {
            throw new IllegalArgumentException("You cannot deactivate yourself or change your own role");
        }
        String hash;
        if (password == null || password.isEmpty()) {
            if (old == null) {
                throw new IllegalArgumentException("A new staff member needs a password");
            }
            hash = old.getPasswordHash();
        } else {
            hash = AuthService.hash(password);
        }
        String newId = id == null ? staffRepo.nextId("S") : id;
        Staff staff;
        if (role == Role.MANAGER) {
            staff = new Manager(newId, cleanName, cleanUser, hash, baseSalary, extra1);
        } else if (role == Role.WAITER) {
            staff = new Waiter(newId, cleanName, cleanUser, hash, baseSalary, extra1);
        } else {
            staff = new Chef(newId, cleanName, cleanUser, hash, baseSalary, extra1, extra2);
        }
        staff.setActive(active);
        staffRepo.save(staff);
        return staff;
    }

    /** Creates or edits a menu item. food = true makes a FoodItem; flag is vegetarian (food) or alcoholic (drink). */
    public MenuItem saveMenuItem(String id, boolean food, String name, double price, boolean flag, boolean available,
                                 Map<String, Double> recipe) throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        String cleanName = required(name, "Name");
        if (price <= 0) {
            throw new IllegalArgumentException("The price must be more than 0");
        }
        if (id != null && menuRepo.findById(id) == null) {
            throw new IllegalArgumentException("No menu item " + id);
        }
        Map<String, Double> cleanRecipe = new LinkedHashMap<>();
        for (String ingredientId : recipe.keySet()) {
            Ingredient ingredient = ingredientRepo.findById(ingredientId);
            if (ingredient == null) {
                throw new IllegalArgumentException("No ingredient " + ingredientId);
            }
            double amount = recipe.get(ingredientId);
            if (amount <= 0) {
                throw new IllegalArgumentException("The amount of " + ingredient.getName() + " must be more than 0");
            }
            cleanRecipe.put(ingredientId, amount);
        }
        String newId = id == null ? menuRepo.nextId("M") : id;
        MenuItem item;
        if (food) {
            item = new FoodItem(newId, cleanName, price, cleanRecipe, flag);
        } else {
            item = new DrinkItem(newId, cleanName, price, cleanRecipe, flag);
        }
        item.setAvailable(available);
        menuRepo.save(item);
        return item;
    }

    /** Old bills are not affected: an order line keeps its own copy of the name and the price. */
    public void deleteMenuItem(String id) throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        menuRepo.delete(id);
    }

    public Table saveTable(String id, int number, int seats) throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        if (number < 1 || seats < 1) {
            throw new IllegalArgumentException("The table number and the seats must be at least 1");
        }
        for (Table other : tableRepo.findAll()) {
            if (other.getNumber() == number && !other.getId().equals(id)) {
                throw new IllegalArgumentException("There is already a table " + number);
            }
        }
        Table old = id == null ? null : tableRepo.findById(id);
        if (id != null && old == null) {
            throw new IllegalArgumentException("No table " + id);
        }
        TableStatus status = old == null ? TableStatus.AVAILABLE : old.getStatus();
        Table table = new Table(id == null ? tableRepo.nextId("T") : id, number, seats, status);
        tableRepo.save(table);
        return table;
    }

    /** A table can be deleted only when nobody sits there and nothing is booked or ordered for it. */
    public void deleteTable(String id) throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        Table table = tableRepo.findById(id);
        if (table == null) {
            return;
        }
        if (table.getStatus() == TableStatus.OCCUPIED) {
            throw new IllegalStateException("Guests are seated at table " + table.getNumber());
        }
        for (Reservation r : reservationRepo.findAll()) {
            boolean active = r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.SEATED;
            if (r.getTableId().equals(id) && active) {
                throw new IllegalStateException("Table " + table.getNumber() + " has a reservation: cancel it first");
            }
        }
        for (Order o : orderRepo.findAll()) {
            boolean open = o.getStatus() != OrderStatus.PAID && o.getStatus() != OrderStatus.CANCELLED;
            if (o.getTableId().equals(id) && open) {
                throw new IllegalStateException("Table " + table.getNumber() + " has an open order");
            }
        }
        tableRepo.delete(id);
    }

    public Ingredient saveIngredient(String id, String name, String unit, double quantity, double minQuantity)
            throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        String cleanName = required(name, "Name");
        String cleanUnit = required(unit, "Unit");
        if (quantity < 0 || minQuantity < 0) {
            throw new IllegalArgumentException("Quantities cannot be negative");
        }
        if (id != null && ingredientRepo.findById(id) == null) {
            throw new IllegalArgumentException("No ingredient " + id);
        }
        Ingredient ingredient = new Ingredient(id == null ? ingredientRepo.nextId("I") : id, cleanName, cleanUnit,
                quantity, minQuantity);
        ingredientRepo.save(ingredient);
        return ingredient;
    }

    /** An ingredient that a recipe still uses cannot be deleted. */
    public void deleteIngredient(String id) throws UnauthorizedActionException {
        auth.require(Role.MANAGER);
        for (MenuItem item : menuRepo.findAll()) {
            if (item.getRecipe().containsKey(id)) {
                throw new IllegalStateException("The recipe of " + item.getName() + " uses this ingredient");
            }
        }
        ingredientRepo.delete(id);
    }

    public List<Staff> getStaff() {
        List<Staff> all = staffRepo.findAll();
        Collections.sort(all, new Comparator<Staff>() {
            @Override
            public int compare(Staff a, Staff b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return all;
    }

    /** Every menu item, also the ones that cannot be ordered now. */
    public List<MenuItem> getMenuItems() {
        List<MenuItem> all = new ArrayList<>(menuRepo.findAll());
        Collections.sort(all);
        return all;
    }

    public List<Table> getTables() {
        List<Table> all = tableRepo.findAll();
        Collections.sort(all, new Comparator<Table>() {
            @Override
            public int compare(Table a, Table b) {
                return Integer.compare(a.getNumber(), b.getNumber());
            }
        });
        return all;
    }

    public List<Ingredient> getIngredients() {
        List<Ingredient> all = ingredientRepo.findAll();
        Collections.sort(all, new Comparator<Ingredient>() {
            @Override
            public int compare(Ingredient a, Ingredient b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return all;
    }

    private static String required(String text, String what) {
        String clean = TextFileRepository.checkText(text == null ? "" : text);
        if (clean.isEmpty()) {
            throw new IllegalArgumentException(what + " is required");
        }
        return clean;
    }
}
