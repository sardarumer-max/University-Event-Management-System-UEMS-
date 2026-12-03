package service;

import model.Event;

/**
 * OCP: Strategy/criteria abstraction for filtering published events.
 * New filter rules can be added as new classes without modifying EventService.
 */
public interface SearchCriteria {

    String getLabel();

    boolean matches(Event event);
}
