package service;

import model.Event;

/** Matches every published event (OPEN or FULL). */
public class AllCriteria implements SearchCriteria {

    @Override
    public String getLabel() {
        return "All Published Events";
    }

    @Override
    public boolean matches(Event event) {
        return true;
    }
}
