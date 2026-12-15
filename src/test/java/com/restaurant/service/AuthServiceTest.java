package com.restaurant.service;

import com.restaurant.AppContext;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.Role;
import com.restaurant.model.user.Staff;
import com.restaurant.repository.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @TempDir
    Path dir;
    AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new AppContext(dir);
        DataSeeder.seedIfEmpty(ctx);
    }

    @Test
    void rightPasswordLogsIn() throws UnauthorizedActionException {
        Staff waiter = ctx.auth.login("waiter", "1234");
        assertEquals(Role.WAITER, waiter.getRole());
        assertSame(waiter, ctx.auth.getCurrentUser());
    }

    @Test
    void wrongPasswordThrows() {
        UnauthorizedActionException e = assertThrows(UnauthorizedActionException.class,
                () -> ctx.auth.login("waiter", "wrong"));
        assertEquals("Wrong username or password", e.getMessage());
        assertThrows(UnauthorizedActionException.class, () -> ctx.auth.login("nobody", "1234"));
        assertNull(ctx.auth.getCurrentUser());
    }

    @Test
    void inactiveUserCannotLogIn() {
        Staff chef = ctx.staffRepo.findById("S3");
        chef.setActive(false);
        ctx.staffRepo.save(chef);
        assertThrows(UnauthorizedActionException.class, () -> ctx.auth.login("chef", "1234"));
    }

    @Test
    void chefCannotDoWaiterWork() throws UnauthorizedActionException {
        ctx.auth.login("chef", "1234");
        assertThrows(UnauthorizedActionException.class, () -> ctx.auth.require(Role.WAITER));
        ctx.auth.require(Role.CHEF);
    }

    @Test
    void managerPassesEveryCheck() throws UnauthorizedActionException {
        ctx.auth.login("manager", "1234");
        ctx.auth.require(Role.WAITER);
        ctx.auth.require(Role.CHEF);
    }

    @Test
    void nobodyLoggedInFailsEveryCheck() throws UnauthorizedActionException {
        assertThrows(UnauthorizedActionException.class, () -> ctx.auth.require(Role.WAITER));
        ctx.auth.login("waiter", "1234");
        ctx.auth.logout();
        assertThrows(UnauthorizedActionException.class, () -> ctx.auth.require(Role.WAITER));
    }

    @Test
    void hashIsStable() {
        assertEquals(AuthService.hash("1234"), AuthService.hash("1234"));
        assertEquals(64, AuthService.hash("1234").length());
        assertNotEquals(AuthService.hash("1234"), AuthService.hash("1235"));
    }
}
