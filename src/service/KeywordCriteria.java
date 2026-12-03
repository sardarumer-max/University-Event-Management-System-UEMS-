package service;

import model.Event;

/** Matches published events whose title contains the keyword (case-insensitive). */
public class KeywordCriteria implements SearchCriteria {

    private String keyword;

    public KeywordCriteria(String keyword) {
        this.keyword = (keyword == null) ? "" : keyword.trim().toLowerCase();
    }

    @Override
    public String getLabel() {
        return "Keyword";
    }

    @Override
    public boolean matches(Event event) {
        return event.getTitle().toLowerCase().contains(keyword);
    }

    public String getKeyword() { return keyword; }
}
