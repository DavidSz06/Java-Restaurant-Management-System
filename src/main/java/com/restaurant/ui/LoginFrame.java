package com.restaurant.ui;

import com.restaurant.AppContext;
import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.repository.DataSeeder;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** The first window: log in by typing, or with one click on a demo button. */
public class LoginFrame extends JFrame {

    private final AppContext ctx;

    public LoginFrame(AppContext ctx) {
        super("Restaurant - Login");
        this.ctx = ctx;

        setLayout(new BorderLayout(8, 8));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);

        fieldsPanel.add(new JLabel("Username:"));
        fieldsPanel.add(usernameField);
        fieldsPanel.add(new JLabel("Password:"));
        fieldsPanel.add(passwordField);
        Ui.pad(fieldsPanel);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        JButton loginButton = new JButton("Login");
        JButton managerButton = new JButton("Manager");
        JButton waiterButton = new JButton("Waiter");
        JButton chefButton = new JButton("Chef");

        loginButton.addActionListener(e ->
                tryLogin(usernameField.getText(), new String(passwordField.getPassword()))
        );
        managerButton.addActionListener(e -> tryLogin("manager", DataSeeder.DEMO_PASSWORD));
        waiterButton.addActionListener(e -> tryLogin("waiter", DataSeeder.DEMO_PASSWORD));
        chefButton.addActionListener(e -> tryLogin("chef", DataSeeder.DEMO_PASSWORD));

        buttonsPanel.add(loginButton);
        buttonsPanel.add(managerButton);
        buttonsPanel.add(waiterButton);
        buttonsPanel.add(chefButton);
        Ui.pad(buttonsPanel);

        add(fieldsPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(loginButton);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 240);
        setLocationRelativeTo(null);
    }

    /** Logs in, opens the main window and closes this one, or shows the error. */
    private void tryLogin(String username, String password) {
        try {
            ctx.auth.login(username, password);
            new MainFrame(ctx).setVisible(true);
            dispose();
        } catch (UnauthorizedActionException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
