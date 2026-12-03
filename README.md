# University Event Management System (UEMS) – Swing GUI Version

**Repository:** [University-Event-Management-System-UEMS-](https://github.com/sardarumer-max/University-Event-Management-System-UEMS-)  
**Course:** Software Design & Analysis (SDA) – Assignment 5  
**Name:** Umer Abdullah  
**Registration No:** 24P-0557

Java Swing desktop implementation of UEMS refactored with SOLID principles: societies propose events, the Student Affairs administrator approves/rejects them and views revenue reports, and students discover, register, pay, attend, receive e-certificates, and submit feedback.

---

## Packages and Classes

| Package | Class / Interface | Type | Purpose |
|---|---|---|---|
| `model` | `User` | abstract class | Common account data, `login()`, `logout()`; abstract `getDashboard()`, `getRole()` |
| `model` | `Student` | concrete (extends `User`) | Student profile and feedback submission |
| `model` | `EventOrganizer` | concrete (extends `User`) | Creates proposals, marks attendance, issues certificates |
| `model` | `Administrator` | concrete (extends `User`) | Approves and rejects event proposals |
| `model` | `Notification` | abstract class | Message, status, formatted content; abstract `send()` |
| `model` | `EmailNotification` | concrete (extends `Notification`) | Formats e-mail with optional ticket attachment |
| `model` | `SMSNotification` | concrete (extends `Notification`) | Formats SMS truncated to max length |
| `model` | `Validatable` | interface | `validate()`, `getValidationMessage()` implemented by `Event` and `Feedback` |
| `model` | `PaymentProcessor` | interface | Payment gateway abstraction (`charge()`, `refund()`, `getStatus()`) |
| `model` | `PaymentGateway` | concrete (implements `PaymentProcessor`) | Simulated external payment gateway |
| `model` | `Event` | concrete (implements `Validatable`) | Event data, department, seats, status, ratings |
| `model` | `Feedback` | concrete (implements `Validatable`) | Rating (1–5) and comment |
| `model` | `Venue` | concrete | Venue capacity and slot conflict tracking |
| `model` | `Registration` | concrete | Student–event link; owns `Ticket` and `Attendance` (composition) |
| `model` | `Ticket` | concrete | QR e-ticket generation and validation |
| `model` | `Attendance` | concrete | QR attendance recording and certificate text |
| `model` | `Payment` | concrete | Fee payment, refund, receipt via `PaymentProcessor` |
| `service` | `DataStore` | concrete | In-memory arrays and preloaded sample data |
| `service` | `AuthService` | concrete | Login, logout, and student roll-number lookup |
| `service` | `FeeCalculator` | concrete | Event and total revenue/participant calculations |
| `service` | `ReportService` | concrete | Participation & revenue report formatting |
| `service` | `SearchCriteria` | interface | Event search filter contract (`matches(Event)`) |
| `service` | `AllCriteria` | concrete (implements `SearchCriteria`) | Matches all published events |
| `service` | `KeywordCriteria` | concrete (implements `SearchCriteria`) | Matches published events by title keyword |
| `service` | `MaxFeeCriteria` | concrete (implements `SearchCriteria`) | Matches published events up to a fee limit |
| `service` | `DepartmentCriteria` | concrete (implements `SearchCriteria`) | OCP extension: filters events by department |
| `service` | `EventService` | concrete | Event discovery, proposals, approvals, attendance, feedback |
| `service` | `NotificationSender` | interface | Notification delivery abstraction |
| `service` | `InMemoryNotificationSender` | concrete (implements `NotificationSender`) | Delivers notifications polymorphically and records logs |
| `service` | `RegistrationService` | concrete | Registration, payment retry, waitlist, cancellation via constructor DI |
| `service` | `OperationResult` | concrete | Service return object (`success`, `message`) for UI feedback |
| `ui` | `MainFrame` | concrete (`JFrame`) | Main window with `JTabbedPane` and live session header |
| `ui` | `LoginPanel` | concrete (`JPanel`) | Login & dynamic role dashboard screen (UC-01) |
| `ui` | `EventsPanel` | concrete (`JPanel`) | Event search table using `SearchCriteria` (UC-02) |
| `ui` | `RegisterPanel` | concrete (`JPanel`) | Register, pay, retry payment, cancel (UC-03 to UC-06) |
| `ui` | `MyRegistrationsPanel` | concrete (`JPanel`) | Student registration and QR e-ticket table |
| `ui` | `OrganizerPanel` | concrete (`JPanel`) | Event proposal form and venue availability check (UC-07 / UC-08) |
| `ui` | `AdminPanel` | concrete (`JPanel`) | Pending proposals approval/rejection and reports (UC-09 / UC-14) |
| `ui` | `AttendanceFeedbackPanel` | concrete (`JPanel`) | QR attendance, e-certificates, and feedback (UC-11 to UC-13) |
| `main` | `Main` | concrete | Wires services via Dependency Injection and launches Swing GUI |

---

## SOLID Refactoring Summary

- **Single Responsibility Principle (SRP):** Removed `generateReport()` from `Administrator` and extracted `FeeCalculator` and `ReportService`; removed `System.out.println` from `model` classes (`EmailNotification`, `SMSNotification`, `EventOrganizer`, `Student`); separated data loading, auth, and event operations into `DataStore`, `AuthService`, and `EventService`; kept business logic out of `ui` panels.
- **Open/Closed Principle (OCP):** Replaced the `switch` in `Main.browseEvents()` and duplicated `Student.searchEvents()` loops with the `SearchCriteria` interface (`AllCriteria`, `KeywordCriteria`, `MaxFeeCriteria`). Proved extensibility by adding `DepartmentCriteria` without changing `EventService.searchEvents(SearchCriteria)`.
- **Dependency Inversion Principle (DIP):** Replaced direct `PaymentGateway` and `new EmailNotification(...)` / `new SMSNotification(...)` coupling in `RegistrationManager` with `PaymentProcessor` and `NotificationSender` interfaces, injected into `RegistrationService` via its constructor from `main.Main`.
- **LSP & ISP (Not Applied):** All `User` and `Notification` subclasses already honor parent contracts (LSP), and `Validatable` only defines two cohesive methods used by every implementer (ISP).

---

## How to Run the GUI

**Eclipse:**
1. `File` → `Import` → `General` → `Existing Projects into Workspace` → select this folder (or right-click the project → **Refresh**).
2. Right-click `src/main/Main.java` → **Run As** → **Java Application**.

**Command line (JDK 17 or newer):**
```bat
javac -d bin src/model/*.java src/service/*.java src/ui/*.java src/main/*.java
java -cp bin main.Main
```

---

## Sample Accounts (Test Data)

| Role | E-mail | Password | Roll No |
|---|---|---|---|
| Student | `ali@uems.edu.pk` | `ali123` | `24P-0101` |
| Student | `sara@uems.edu.pk` | `sara123` | `24P-0102` |
| Student | `hamza@uems.edu.pk` | `hamza123` | `24P-0103` |
| Organizer | `ayesha@uems.edu.pk` | `org123` | – |
| Administrator | `admin@uems.edu.pk` | `admin123` | – |

---

## GUI Screenshots

### 1. Login & Role Dashboard (`LoginPanel`)
![Login Screen](Screenshots/Login%20screenshot.png)

### 2. Browse & Search Events (`EventsPanel`)
![Events Search Screen](Screenshots/eventstabGUI.png)

### 3. Registration, Payment & Validation (`RegisterPanel`)
![Register and Pay Screen](Screenshots/REGISTER%20%26%20PAY.png)

### 4. Admin Proposals & Reports (`AdminPanel`)
![Admin Panel Screen](Screenshots/ADMINTAB.png)
