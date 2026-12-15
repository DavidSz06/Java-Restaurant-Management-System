package com.restaurant;

import com.restaurant.model.dining.Reservation;
import com.restaurant.model.dining.Table;
import com.restaurant.model.menu.MenuItem;
import com.restaurant.model.order.Order;
import com.restaurant.model.user.Staff;
import com.restaurant.model.warehouse.Ingredient;
import com.restaurant.repository.IngredientRepository;
import com.restaurant.repository.MenuRepository;
import com.restaurant.repository.OrderRepository;
import com.restaurant.repository.Repository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.StaffRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.service.AuthService;
import com.restaurant.service.InventoryService;
import com.restaurant.service.ManagementService;
import com.restaurant.service.OrderService;
import com.restaurant.service.ReportService;
import com.restaurant.service.ReservationService;
import com.restaurant.service.TableService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Creates one instance of every repository and every service, and hands them out.
 * The fields are typed with the Repository interface, so nothing else knows where the data lives.
 */
public class AppContext {

    public final Repository<Staff> staffRepo;
    public final Repository<MenuItem> menuRepo;
    public final Repository<Ingredient> ingredientRepo;
    public final Repository<Table> tableRepo;
    public final Repository<Order> orderRepo;
    public final Repository<Reservation> reservationRepo;
    public final String storageName;

    public final AuthService auth;
    public final InventoryService inventory;
    public final TableService tables;
    public final OrderService orders;
    public final ReservationService reservations;
    public final ReportService reports;
    public final ManagementService management;

    /** Text-file storage in dataDir (created if missing). */
    public AppContext(Path dataDir) {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the data folder " + dataDir);
        }
        staffRepo = new StaffRepository(dataDir.resolve("staff.txt"));
        menuRepo = new MenuRepository(dataDir.resolve("menu.txt"));
        ingredientRepo = new IngredientRepository(dataDir.resolve("ingredients.txt"));
        tableRepo = new TableRepository(dataDir.resolve("tables.txt"));
        orderRepo = new OrderRepository(dataDir.resolve("orders.txt"));
        reservationRepo = new ReservationRepository(dataDir.resolve("reservations.txt"));
        storageName = "files";

        auth = new AuthService(staffRepo);
        inventory = new InventoryService(ingredientRepo, auth);
        tables = new TableService(tableRepo, reservationRepo);
        orders = new OrderService(orderRepo, menuRepo, ingredientRepo, tables, auth);
        reservations = new ReservationService(reservationRepo, tableRepo, tables, auth);
        reports = new ReportService(orderRepo);
        management = new ManagementService(staffRepo, menuRepo, ingredientRepo, tableRepo, reservationRepo,
                orderRepo, auth);
    }
}
