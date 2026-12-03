package service;

import model.Attendance;
import model.Event;
import model.EventOrganizer;
import model.Registration;
import model.Venue;

/**
 * SRP + OCP: manages event discovery (via SearchCriteria), proposals, approvals,
 * attendance marking, certificates, and feedback.
 */
public class EventService {

    private DataStore dataStore;

    public EventService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    /** OCP: works with any SearchCriteria implementation without type-checking or switch. */
    public Event[] searchEvents(SearchCriteria criteria) {
        Event[] all = dataStore.getEvents();
        int count = dataStore.getEventCount();
        Event[] temp = new Event[count];
        int matchCount = 0;

        for (int i = 0; i < count; i++) {
            Event e = all[i];
            boolean published = e.getStatus().equals("OPEN") || e.getStatus().equals("FULL");
            if (published && (criteria == null || criteria.matches(e))) {
                temp[matchCount] = e;
                matchCount++;
            }
        }

        Event[] result = new Event[matchCount];
        for (int i = 0; i < matchCount; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Event[] getPublishedEvents() {
        return searchEvents(new AllCriteria());
    }

    public Event[] getAllEvents() {
        int count = dataStore.getEventCount();
        Event[] all = dataStore.getEvents();
        Event[] result = new Event[count];
        for (int i = 0; i < count; i++) {
            result[i] = all[i];
        }
        return result;
    }

    public Event[] getPendingEvents() {
        int count = dataStore.getEventCount();
        Event[] all = dataStore.getEvents();
        Event[] temp = new Event[count];
        int pendingCount = 0;
        for (int i = 0; i < count; i++) {
            if (all[i].getStatus().equals("PENDING")) {
                temp[pendingCount] = all[i];
                pendingCount++;
            }
        }
        Event[] result = new Event[pendingCount];
        for (int i = 0; i < pendingCount; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    // ---------- overloaded search helpers ----------

    public Event findEvent(int eventId) {
        Event[] all = dataStore.getEvents();
        int count = dataStore.getEventCount();
        for (int i = 0; i < count; i++) {
            if (all[i].getEventId() == eventId) {
                return all[i];
            }
        }
        return null;
    }

    public Event findEvent(String title) {
        if (title == null) {
            return null;
        }
        Event[] all = dataStore.getEvents();
        int count = dataStore.getEventCount();
        for (int i = 0; i < count; i++) {
            if (all[i].getTitle().equalsIgnoreCase(title.trim())) {
                return all[i];
            }
        }
        return null;
    }

    // ---------- UC-07 & UC-08: Create Proposal ----------

    public OperationResult submitProposal(String title, String startTime, int hoursToStart,
                                          int capacity, double fee, Venue venue, String department) {
        EventOrganizer organizer = dataStore.getOrganizer();
        int nextId = dataStore.getNextEventId();
        Event created = organizer.createProposal(nextId, title, startTime, hoursToStart, capacity, fee, venue, department);
        if (created == null) {
            return new OperationResult(false, organizer.getLastErrorMessage());
        }
        if (!dataStore.addEvent(created)) {
            venue.release(created.getEventId());
            return new OperationResult(false, "Event storage limit reached.");
        }
        return new OperationResult(true, "Proposal submitted (PENDING approval): " + created.getSummary());
    }

    // ---------- UC-09: Approve / Reject ----------

    public OperationResult approveEvent(int eventId, String remarks) {
        Event e = findEvent(eventId);
        if (e == null) {
            return new OperationResult(false, "Event #" + eventId + " not found.");
        }
        if (dataStore.getAdmin().approveEvent(e, remarks)) {
            return new OperationResult(true, "Event #" + eventId + " approved and published (OPEN). Organizer notified: \"" + remarks + "\"");
        }
        return new OperationResult(false, "Decision failed: event #" + eventId + " is not pending.");
    }

    public OperationResult rejectEvent(int eventId, String remarks) {
        Event e = findEvent(eventId);
        if (e == null) {
            return new OperationResult(false, "Event #" + eventId + " not found.");
        }
        if (dataStore.getAdmin().rejectEvent(e, remarks)) {
            return new OperationResult(true, "Event #" + eventId + " rejected and venue slot released. Remarks: \"" + remarks + "\"");
        }
        return new OperationResult(false, "Decision failed: event #" + eventId + " is not pending.");
    }

    // ---------- UC-11 & UC-12: Attendance & Certificates ----------

    public OperationResult markAttendance(RegistrationService regService, int eventId, String qr) {
        Event e = findEvent(eventId);
        if (e == null) {
            return new OperationResult(false, "Event #" + eventId + " not found.");
        }
        boolean recorded = dataStore.getOrganizer().markAttendance(
                regService.getRegistrations(), regService.getRegCount(), e, qr);
        if (recorded) {
            return new OperationResult(true, "Attendance recorded for QR " + qr + " (" + e.getTitle() + ").");
        }
        return new OperationResult(false, "Invalid, mismatched, or already used QR ticket.");
    }

    public OperationResult issueCertificates(RegistrationService regService, int eventId) {
        Event e = findEvent(eventId);
        if (e == null) {
            return new OperationResult(false, "Event #" + eventId + " not found.");
        }
        Registration[] regs = regService.getRegistrations();
        int count = regService.getRegCount();
        int issued = dataStore.getOrganizer().issueCertificates(regs, count, e);
        if (issued == 0) {
            return new OperationResult(false, "No attendees marked present yet for '" + e.getTitle() + "'.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(issued).append(" certificate(s) issued for '").append(e.getTitle()).append("':\n");
        for (int i = 0; i < count; i++) {
            Attendance a = regs[i].getAttendance();
            if (regs[i].getEvent() == e && a != null && a.isPresent()) {
                sb.append("  ").append(a.generateCertificate(regs[i].getStudent().getName(), e.getTitle())).append("\n");
            }
        }
        return new OperationResult(true, sb.toString().trim());
    }

    // ---------- UC-13: Feedback ----------

    public OperationResult submitFeedback(RegistrationService regService, int regId, int stars, String comment) {
        Registration r = regService.findRegistration(regId);
        if (r == null || r.getAttendance() == null || !r.getAttendance().isPresent()) {
            return new OperationResult(false, "Feedback is allowed only for confirmed events where attendance was marked present.");
        }
        int feedbackId = dataStore.consumeNextFeedbackId();
        boolean ok = r.getStudent().submitFeedback(r.getEvent(), feedbackId, stars, comment);
        if (!ok) {
            return new OperationResult(false, "Feedback rejected: " + r.getStudent().getLastFeedbackMessage());
        }
        return new OperationResult(true,
                String.format("Thank you! Average rating of '%s' is now %.1f / 5.0.",
                        r.getEvent().getTitle(), r.getEvent().getAverageRating()));
    }
}
