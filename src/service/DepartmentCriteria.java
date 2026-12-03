package service;

import model.Event;

/**
 * OCP Proof of Extension: added without modifying EventService or any existing criteria class.
 * Filters published events by department/category (FR-05).
 */
public class DepartmentCriteria implements SearchCriteria {

    private String department;

    public DepartmentCriteria(String department) {
        this.department = (department == null) ? "" : department.trim().toLowerCase();
    }

    @Override
    public String getLabel() {
        return "Department";
    }

    @Override
    public boolean matches(Event event) {
        if (department.isEmpty()) {
            return true;
        }
        return event.getDepartment().toLowerCase().contains(department);
    }

    public String getDepartment() { return department; }
}
