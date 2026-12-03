package service;

import model.Event;

/**
 * SRP: formats participation and revenue reports using FeeCalculator.
 * Extracted out of Administrator.generateReport() in Assignment 4.
 */
public class ReportService {

    private FeeCalculator feeCalculator;

    public ReportService(FeeCalculator feeCalculator) {
        this.feeCalculator = feeCalculator;
    }

    public String generateReport(Event[] events, int count) {
        StringBuilder sb = new StringBuilder();
        sb.append("PARTICIPATION & REVENUE REPORT\n");
        sb.append("--------------------------------------------------\n");
        for (int i = 0; i < count; i++) {
            Event e = events[i];
            if (e != null) {
                double revenue = feeCalculator.calculateEventRevenue(e);
                sb.append(String.format("  #%d %-22s | %-7s | %d/%d seats (%d%%) | Rs %.2f | Rating %.1f%n",
                        e.getEventId(), e.getTitle(), e.getDepartment(),
                        e.getSeatsTaken(), e.getCapacity(), e.getOccupancyPercent(),
                        revenue, e.getAverageRating()));
            }
        }
        sb.append("--------------------------------------------------\n");
        sb.append("TOTAL PARTICIPANTS: ").append(feeCalculator.calculateTotalParticipants(events, count)).append("\n");
        sb.append(String.format("TOTAL REVENUE: Rs %.2f", feeCalculator.calculateTotalRevenue(events, count)));
        return sb.toString();
    }
}
