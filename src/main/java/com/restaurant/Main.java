package com.restaurant;

import com.restaurant.repository.DataSeeder;
import com.restaurant.ui.LoginFrame;

import javax.swing.SwingUtilities;

import java.nio.file.Path;

/** Starts the application. Run it from the Project folder: the data/ folder is a relative path. */
public class Main {

    public static void main(String[] args) {
        AppContext ctx = new AppContext(Path.of("data"));
        DataSeeder.seedIfEmpty(ctx);
        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }
}
