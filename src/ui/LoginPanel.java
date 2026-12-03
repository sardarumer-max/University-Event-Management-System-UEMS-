package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.User;
import service.AuthService;

/**
 * Login & role dashboard screen (UC-01).
 */
public class LoginPanel extends JPanel {

    private AuthService authService;
    private MainFrame mainFrame;

    private JTextField emailField;
    private JTextField passwordField;
    private JTextArea dashboardArea;

    public LoginPanel(AuthService authService, MainFrame mainFrame) {
        this.authService = authService;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Account Login & Role Dashboard (UC-01)");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("University E-mail:"));
        emailField = new JTextField(24);
        form.add(emailField);

        form.add(new JLabel("Password:"));
        passwordField = new JTextField(24);
        form.add(passwordField);

        form.add(new JLabel("Sample Accounts:"));
        form.add(new JLabel("ali@uems.edu.pk / ali123 | ayesha@uems.edu.pk / org123 | admin@uems.edu.pk / admin123"));
        top.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton loginBtn = new JButton("Login");
        JButton logoutBtn = new JButton("Logout");
        buttons.add(loginBtn);
        buttons.add(logoutBtn);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        dashboardArea = new JTextArea(14, 50);
        dashboardArea.setEditable(false);
        dashboardArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        dashboardArea.setText("Enter your e-mail and password, then click Login to load your role dashboard.");
        add(new JScrollPane(dashboardArea), BorderLayout.CENTER);

        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authService.logout();
                emailField.setText("");
                passwordField.setText("");
                dashboardArea.setText("Logged out.");
                mainFrame.updateSessionStatus();
            }
        });
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String pwd = passwordField.getText().trim();

        if (email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both e-mail and password.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User u = authService.login(email, pwd);
        if (u == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid university e-mail or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        dashboardArea.setText("Login successful as " + u.getRole() + ".\n\n" + u.getDashboard());
        mainFrame.updateSessionStatus();
    }
}
