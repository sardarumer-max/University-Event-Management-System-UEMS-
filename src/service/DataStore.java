package service;

import model.Administrator;
import model.Event;
import model.EventOrganizer;
import model.Student;
import model.User;
import model.Venue;

/**
 * SRP: Holds in-memory entity arrays and preloads sample records for the application.
 * Extracted out of Main.java from Assignment 4.
 */
public class DataStore {

    private Venue[] venues = new Venue[10];
    private int venueCount = 0;

    private Student[] students = new Student[10];
    private int studentCount = 0;

    private User[] users = new User[15];
    private int userCount = 0;

    private Event[] events = new Event[30];
    private int eventCount = 0;

    private int nextEventId = 1;
    private int nextFeedbackId = 1;

    private EventOrganizer organizer;
    private Administrator admin;

    public DataStore() {
        loadSampleData();
    }

    private void loadSampleData() {
        venues[0] = new Venue(1, "Main Auditorium", 300, "Admin Block");
        venues[1] = new Venue(2, "Seminar Hall", 80, "CS Block, 1st floor");
        venues[2] = new Venue(3, "CS Lab 2", 40, "CS Block, ground floor");
        venueCount = 3;

        students[0] = new Student(1, "Ali Khan", "ali@uems.edu.pk", "ali123", "24P-0101", "CS", 5, "0300-1111111");
        students[1] = new Student(2, "Sara Ahmed", "sara@uems.edu.pk", "sara123", "24P-0102", "SE", 3, "0300-2222222");
        students[2] = new Student(3, "Hamza Tariq", "hamza@uems.edu.pk", "hamza123", "24P-0103");
        students[2].setPhone("0300-3333333");
        studentCount = 3;

        organizer = new EventOrganizer(4, "Ayesha Noor", "ayesha@uems.edu.pk", "org123",
                "President", "0300-4444444", "Computing Society");
        admin = new Administrator(5, "Imran Shah", "admin@uems.edu.pk", "admin123",
                "Student Affairs Office", 2);

        users[0] = students[0];
        users[1] = students[1];
        users[2] = students[2];
        users[3] = organizer;
        users[4] = admin;
        userCount = 5;

        addSeedEvent(organizer.createProposal(nextEventId, "Coding Competition", "2026-12-10 10:00", 360, 2, 0, venues[2], "CS"), true);
        addSeedEvent(organizer.createProposal(nextEventId, "AI Workshop", "2026-12-12 14:00", 408, 30, 500, venues[1], "CS"), true);
        addSeedEvent(organizer.createProposal(nextEventId, "Career Fair", "2026-11-26 11:00", 20, 150, 0, venues[0], "Career"), true);
        addSeedEvent(organizer.createProposal(nextEventId, "Sports Gala", "2026-12-15 09:00", 480, 200, 200, venues[0], "Sports"), false);
        addSeedEvent(organizer.createProposal(nextEventId, "Cybersecurity Seminar", "2026-12-18 15:00", 550, 50, 300, venues[1], "SE"), true);
    }

    private void addSeedEvent(Event e, boolean approve) {
        if (e != null && eventCount < events.length) {
            events[eventCount] = e;
            eventCount++;
            nextEventId++;
            if (approve) {
                admin.approveEvent(e, "Approved");
            }
        }
    }

    public boolean addEvent(Event e) {
        if (e == null || eventCount >= events.length) {
            return false;
        }
        events[eventCount] = e;
        eventCount++;
        nextEventId++;
        return true;
    }

    public Venue[] getVenues() {
        Venue[] list = new Venue[venueCount];
        for (int i = 0; i < venueCount; i++) {
            list[i] = venues[i];
        }
        return list;
    }

    public Student[] getStudents() {
        Student[] list = new Student[studentCount];
        for (int i = 0; i < studentCount; i++) {
            list[i] = students[i];
        }
        return list;
    }

    public User[] getUsers() { return users; }
    public int getUserCount() { return userCount; }

    public Event[] getEvents() { return events; }
    public int getEventCount() { return eventCount; }

    public int getNextEventId() { return nextEventId; }
    public int consumeNextFeedbackId() { return nextFeedbackId++; }

    public EventOrganizer getOrganizer() { return organizer; }
    public Administrator getAdmin() { return admin; }
}
