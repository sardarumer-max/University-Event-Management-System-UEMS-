package service;

import model.EmailNotification;
import model.Event;
import model.Payment;
import model.PaymentProcessor;
import model.Registration;
import model.SMSNotification;
import model.Student;
import model.Ticket;

/**
 * SRP + DIP: Refactored from Assignment 4's RegistrationManager.
 * Depends on PaymentProcessor and NotificationSender abstractions, both injected
 * via the constructor (Dependency Injection) instead of instantiating concrete classes.
 */
public class RegistrationService {

    private PaymentProcessor paymentProcessor;
    private NotificationSender notificationSender;
    private int maxAttempts;
    private int cancelWindowHours;
    private int activeRequests;

    private Registration[] registrations = new Registration[100];
    private int regCount = 0;
    private Payment[] payments = new Payment[100];
    private int payCount = 0;
    private int nextNotificationId = 1;

    public RegistrationService(PaymentProcessor paymentProcessor,
                               NotificationSender notificationSender,
                               int maxAttempts,
                               int cancelWindowHours) {
        this.paymentProcessor = paymentProcessor;
        this.notificationSender = notificationSender;
        this.maxAttempts = maxAttempts;
        this.cancelWindowHours = cancelWindowHours;
        this.activeRequests = 0;
    }

    // =============== UC-03 Register for Event ===============

    public OperationResult register(Student s, Event e, double walletBalance) {
        activeRequests++;
        if (s == null) {
            return new OperationResult(false, "Student not found.");
        }
        if (e == null || !(e.getStatus().equals("OPEN") || e.getStatus().equals("FULL"))) {
            return new OperationResult(false, "Registration is closed for this event.");
        }
        if (isDuplicate(s, e)) {
            return new OperationResult(false, "Student " + s.getRollNo() + " is already registered for '" + e.getTitle() + "'.");
        }

        Registration r = new Registration(100 + regCount + 1, s, e);
        registrations[regCount] = r;
        regCount++;

        if (!e.hasSeats()) {
            int pos = r.joinWaitlist(countWaitlisted(e) + 1);
            notificationSender.send(new SMSNotification(nextNotificationId++, s, s.getPhone(),
                    "the event '" + e.getTitle() + "' is full. You are number " + pos + " on the waitlist."));
            return new OperationResult(true,
                    "Event is full. Registration #" + r.getRegId() + " placed on WAITLIST (position " + pos + ").\n"
                    + notificationSender.getLastMessage());
        }

        String receiptLine = "";
        if (e.isPaid()) {
            Payment p = new Payment(500 + payCount + 1, r, e.getFee(), paymentProcessor);
            payments[payCount] = p;
            payCount++;
            if (!p.process(walletBalance)) {
                return new OperationResult(false,
                        "Payment declined (attempt " + p.getAttempts() + " of " + maxAttempts
                        + "). Registration #" + r.getRegId() + " is PENDING — use 'Retry Payment'.");
            }
            receiptLine = "\n" + p.generateReceipt();
        }

        finish(r);
        return new OperationResult(true,
                "Registration #" + r.getRegId() + " is CONFIRMED! QR Code: " + r.getTicket().getQrCode()
                + receiptLine + "\n" + notificationSender.getLastMessage());
    }

    // =============== UC-04 Retry Payment ===============

    public OperationResult retryPayment(int regId, double walletBalance) {
        Registration r = findRegistration(regId);
        Payment p = findPayment(regId);
        if (r == null || p == null || !r.getStatus().equals("PENDING")) {
            return new OperationResult(false, "No pending payment found for registration #" + regId + ".");
        }

        if (p.process(walletBalance)) {
            String receipt = p.generateReceipt();
            if (r.getEvent().hasSeats()) {
                finish(r);
                return new OperationResult(true,
                        "Payment succeeded! Registration #" + regId + " is CONFIRMED (QR: "
                        + r.getTicket().getQrCode() + ").\n" + receipt + "\n" + notificationSender.getLastMessage());
            } else {
                p.refund();
                int pos = r.joinWaitlist(countWaitlisted(r.getEvent()) + 1);
                return new OperationResult(true,
                        "Event filled up meanwhile: fee refunded (" + receipt + "). Placed on waitlist at position " + pos + ".");
            }
        }

        if (p.getAttempts() >= maxAttempts) {
            r.cancel();
            return new OperationResult(false,
                    "Payment failed " + maxAttempts + " times. Registration #" + regId + " has been CANCELLED.");
        }
        return new OperationResult(false,
                "Payment declined (attempt " + p.getAttempts() + " of " + maxAttempts + ").");
    }

    private void finish(Registration r) {
        Event e = r.getEvent();
        r.confirm();
        e.decrementSeats();
        Ticket t = r.generateTicket();
        EmailNotification email = new EmailNotification(nextNotificationId++, r.getStudent(),
                "Registration confirmed: " + e.getTitle(),
                "your seat for '" + e.getTitle() + "' on " + e.getStartTime() + " is confirmed (Reg "
                        + r.getRegId() + ").");
        email.attachTicket(t);
        notificationSender.send(email);
    }

    // =============== UC-06 Cancel Registration ===============

    public OperationResult cancel(int regId) {
        Registration r = findRegistration(regId);
        if (r == null || r.getStatus().equals("CANCELLED")) {
            return new OperationResult(false, "Registration #" + regId + " not found or already cancelled.");
        }
        Event e = r.getEvent();
        if (e.getHoursToStart() < cancelWindowHours) {
            return new OperationResult(false,
                    "Too late: cancellation is allowed only up to " + cancelWindowHours + " hours before the event.");
        }

        boolean wasConfirmed = r.getStatus().equals("CONFIRMED");
        boolean wasWaitlisted = r.getStatus().equals("WAITLISTED");
        int oldPosition = r.getWaitlistPosition();
        r.cancel();

        StringBuilder msg = new StringBuilder();
        msg.append("Registration #").append(regId).append(" cancelled.");

        Payment p = findPayment(regId);
        if (p != null && p.refund()) {
            msg.append("\nRefund issued: ").append(p.generateReceipt());
        }

        notificationSender.send(new SMSNotification(nextNotificationId++, r.getStudent(), r.getStudent().getPhone(),
                "your registration " + regId + " for '" + e.getTitle() + "' is cancelled."));
        msg.append("\n").append(notificationSender.getLastMessage());

        if (wasConfirmed) {
            e.releaseSeat();
            Registration promoted = promoteFromWaitlist(e);
            if (promoted != null) {
                msg.append("\nWaitlist promoted: ").append(promoted.getStudent().getName())
                   .append(" (Reg #").append(promoted.getRegId()).append(" -> ").append(promoted.getStatus()).append(").");
            }
        } else if (wasWaitlisted) {
            shiftWaitlist(e, oldPosition);
        }

        return new OperationResult(true, msg.toString());
    }

    public Registration promoteFromWaitlist(Event e) {
        Registration first = null;
        for (int i = 0; i < regCount; i++) {
            if (registrations[i].getEvent() == e && registrations[i].getStatus().equals("WAITLISTED")
                    && registrations[i].getWaitlistPosition() == 1) {
                first = registrations[i];
                break;
            }
        }
        if (first == null) {
            return null;
        }
        shiftWaitlist(e, 1);
        if (e.isPaid()) {
            first.setStatus("PENDING");
            first.setWaitlistPosition(0);
            payments[payCount] = new Payment(500 + payCount + 1, first, e.getFee(), paymentProcessor);
            payCount++;
        } else {
            finish(first);
        }
        return first;
    }

    private void shiftWaitlist(Event e, int position) {
        for (int i = 0; i < regCount; i++) {
            Registration r = registrations[i];
            if (r.getEvent() == e && r.getStatus().equals("WAITLISTED") && r.getWaitlistPosition() > position) {
                r.setWaitlistPosition(r.getWaitlistPosition() - 1);
            }
        }
    }

    private boolean isDuplicate(Student s, Event e) {
        for (int i = 0; i < regCount; i++) {
            if (registrations[i].getStudent() == s && registrations[i].getEvent() == e
                    && !registrations[i].getStatus().equals("CANCELLED")) {
                return true;
            }
        }
        return false;
    }

    private int countWaitlisted(Event e) {
        int n = 0;
        for (int i = 0; i < regCount; i++) {
            if (registrations[i].getEvent() == e && registrations[i].getStatus().equals("WAITLISTED")) {
                n++;
            }
        }
        return n;
    }

    public Registration findRegistration(int regId) {
        for (int i = 0; i < regCount; i++) {
            if (registrations[i].getRegId() == regId) {
                return registrations[i];
            }
        }
        return null;
    }

    public Payment findPayment(int regId) {
        Payment last = null;
        for (int i = 0; i < payCount; i++) {
            if (payments[i].getRegistration().getRegId() == regId) {
                last = payments[i];
            }
        }
        return last;
    }

    public Registration[] getRegistrationsForStudent(Student s) {
        if (s == null) {
            return new Registration[0];
        }
        Registration[] temp = new Registration[regCount];
        int match = 0;
        for (int i = 0; i < regCount; i++) {
            if (registrations[i].getStudent() == s) {
                temp[match] = registrations[i];
                match++;
            }
        }
        Registration[] result = new Registration[match];
        for (int i = 0; i < match; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Registration[] getRegistrations() { return registrations; }
    public int getRegCount() { return regCount; }
    public int getMaxAttempts() { return maxAttempts; }
    public int getCancelWindowHours() { return cancelWindowHours; }
    public int getActiveRequests() { return activeRequests; }
}
