package service;

import model.Student;
import model.User;

/**
 * SRP: handles authentication and user/student lookup (UC-01).
 * Uses runtime polymorphism over the User[] array in DataStore.
 */
public class AuthService {

    private DataStore dataStore;
    private User currentUser;

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        User[] users = dataStore.getUsers();
        int count = dataStore.getUserCount();
        for (int i = 0; i < count; i++) {
            User u = users[i];
            if (u != null && u.login(email.trim(), password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public void logout() {
        if (currentUser != null) {
            currentUser.logout();
            currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Student findStudentByRollNo(String rollNo) {
        if (rollNo == null) {
            return null;
        }
        Student[] students = dataStore.getStudents();
        for (int i = 0; i < students.length; i++) {
            if (students[i] != null && students[i].getRollNo().equalsIgnoreCase(rollNo.trim())) {
                return students[i];
            }
        }
        return null;
    }
}
