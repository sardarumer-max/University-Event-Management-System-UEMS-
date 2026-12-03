package service;

import model.Event;

/** Matches published events with fee <= maxFee. */
public class MaxFeeCriteria implements SearchCriteria {

    private double maxFee;

    public MaxFeeCriteria(double maxFee) {
        this.maxFee = maxFee;
    }

    @Override
    public String getLabel() {
        return "Maximum Fee (Rs)";
    }

    @Override
    public boolean matches(Event event) {
        return event.getFee() <= maxFee;
    }

    public double getMaxFee() { return maxFee; }
}
