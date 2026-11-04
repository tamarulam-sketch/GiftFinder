package com.example.myprojectb;

/**
 * מחלקה אבסטרקטית המייצגת מתנה באופן כללי.
 * OnlineGift יורשת ממנה ומוסיפה התנהגות של חיפוש באינטרנט.
 */
public abstract class Gift implements Favoritable {
    protected String id;
    protected String title;
    protected String description;
    protected String searchQuery;

    public Gift() {
        // בנאי ריק נדרש עבור Gson.
    }

    public Gift(String id, String title, String description, String searchQuery) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.searchQuery = searchQuery;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSearchQuery() { return searchQuery; }

    public abstract String getSearchUrl();
}