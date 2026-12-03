package service;

import model.Event;

/**
 * SRP: calculates event revenue and total participation fees.
 * Extracted out of Administrator.generateReport() in Assignment 4.
 */
public class FeeCalculator {

    public double calculateEventRevenue(Event event) {
        if (event == null) {
            return 0.0;
        }
        return event.getSeatsTaken() * event.getFee();
    }

    public double calculateTotalRevenue(Event[] events, int count) {
        double total = 0.0;
        for (int i = 0; i < count; i++) {
            total += calculateEventRevenue(events[i]);
        }
        return total;
    }

    public int calculateTotalParticipants(Event[] events, int count) {
        int totalSeats = 0;
        for (int i = 0; i < count; i++) {
            if (events[i] != null) {
                totalSeats += events[i].getSeatsTaken();
            }
        }
        return totalSeats;
    }
}
