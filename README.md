# Restaurant Management System

OOP miniproject — Dávid Szilágyi, group 30423/2.

A Java Swing desktop application for a small restaurant: login by role (manager, waiter, chef),
tables, orders with automatic stock deduction, kitchen statuses, payment with tax and discount,
warehouse, reservations with overlap check, a daily report, and a Manage tab where the manager edits
staff, menu (with recipes), tables and ingredients. Data is saved in text files.

The full documentation (task description, GUI sketch, CRC cards, class diagrams, algorithms) is
`Restaurant Management System.docx` (and `.pdf`); the class diagrams are also separate files:
`uml-architecture.png` and `uml-model.png`. In the submitted archive they are in the top folder,
in the project repository in `docs/`.

## Requirements

- Java 17 or newer (`java -version`).
- Maven is **not** needed: the project contains the Maven Wrapper (`mvnw.cmd` on Windows, `mvnw` on Linux/macOS).
  The first run downloads Maven, so it needs internet once.

## Run the compiled application

```
java -jar restaurant-management-system.jar
```

or double-click `run.bat`. (Double-clicking the `.jar` itself may start an older Java that Windows has
linked to `.jar` files; the program needs Java 17 or newer, `run.bat` uses the `java` on the PATH.)

On the first start a `data/` folder with demo data is created next to where you start it.

Demo users (all with password `1234`): `manager`, `waiter`, `chef` — or use the three demo buttons
on the login window.

## Build from source

In the project folder:

```
mvnw.cmd test       # runs the 77 unit tests
mvnw.cmd package    # tests + builds target/restaurant-management-system.jar
java -jar target/restaurant-management-system.jar
```

Or open the folder in IntelliJ IDEA (it is a Maven project) and run `com.restaurant.Main`.
Start the program from the project folder: `data/` is a relative path.

## Structure

```
src/main/java/com/restaurant/
  Main.java, AppContext.java
  model/        Staff, Manager, Waiter, Chef, MenuItem, FoodItem, DrinkItem, Ingredient,
                Table, Reservation, Order, OrderItem, Bill, enums
  repository/   Repository<T>, TextFileRepository<T> and one subclass per data file, DataSeeder
  service/      AuthService, OrderService, ReservationService, TableService, InventoryService, ReportService,
                ManagementService
  exception/    four checked exceptions
  ui/           LoginFrame, MainFrame, panels/ (and panels/manage/ for the manager's editors)
src/test/java/  JUnit 5 tests (13 test classes)
docs/           documentation and UML diagrams
```
