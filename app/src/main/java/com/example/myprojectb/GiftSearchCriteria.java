package com.example.myprojectb;

/**
 * אובייקט שמרכז את כל הפרטים שהמשתמש הזין בחיפוש.
 */
public class GiftSearchCriteria {
    private String name;
    private String city;
    private int budget;
    private String forWho;

    public GiftSearchCriteria(String name, String city, int budget, String forWho) {
        this.name = name;
        this.city = city;
        this.budget = budget;
        this.forWho = forWho;
    }

    public String getName() { return name; }
    public String getCity() { return city; }
    public int getBudget() { return budget; }
    public String getForWho() { return forWho; }
}