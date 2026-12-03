package main;

import javax.swing.SwingUtilities;

import model.PaymentGateway;
import model.PaymentProcessor;
import model.Student;
import service.AuthService;
import service.DataStore;
import service.EventService;
import service.FeeCalculator;
import service.InMemoryNotificationSender;
import service.NotificationSender;
import service.RegistrationService;
import service.ReportService;
import ui.MainFrame;

/**
 * Application entry point (Assignment 5).
 * Wires services using Dependency Injection (DIP) and launches the Swing GUI.
 */
public class Main {

    public static void main(String[] args) {
        DataStore dataStore = new DataStore();

        // DIP: construct concrete dependencies here and inject abstractions into services
        PaymentProcessor paymentProcessor = new PaymentGateway("UEMS-MERCHANT-01", "https://pay.example/api", 30);
        NotificationSender notificationSender = new InMemoryNotificationSender();
        FeeCalculator feeCalculator = new FeeCalculator();

        final AuthService authService = new AuthService(dataStore);
        final EventService eventService = new EventService(dataStore);
        final ReportService reportService = new ReportService(feeCalculator);
        final RegistrationService registrationService = new RegistrationService(
                paymentProcessor, notificationSender, 3, 24);

        // Preload 2 sample registrations so My Registrations & Reports are populated at startup
        Student sara = authService.findStudentByRollNo("24P-0102");
        Student hamza = authService.findStudentByRollNo("24P-0103");
        registrationService.register(sara, eventService.findEvent(3), 0);
        registrationService.register(hamza, eventService.findEvent(5), 500);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame(
                        dataStore, authService, eventService, registrationService, reportService);
                frame.setVisible(true);
            }
        });
    }
}
