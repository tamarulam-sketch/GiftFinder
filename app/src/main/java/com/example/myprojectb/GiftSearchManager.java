package com.example.myprojectb;

import java.util.ArrayList;

/**
 * אחראית ליצירת הצעות חיפוש לפי פרטי המשתמש.
 * כל הצעה מובילה לחיפוש אינטרנטי מתאים.
 */
public class GiftSearchManager {

    public ArrayList<OnlineGift> searchGifts(GiftSearchCriteria criteria) {
        ArrayList<OnlineGift> gifts = new ArrayList<>();

        String recipient = criteria.getForWho();
        String city = criteria.getCity();
        int budget = criteria.getBudget();

        String[] titles = {
                "מתנה אישית ומעוצבת",
                "חוויה מיוחדת",
                "מארז מתנה מפנק",
                "אקססוריז ותכשיטים",
                "מתנה לבית ולחדר",
                "ספרים ומתנות יצירתיות"
        };

        String[] descriptions = {
                "רעיונות למתנה אישית שאפשר להתאים למקבל המתנה",
                "רעיונות לפעילות או חוויה מיוחדת",
                "מארזים מוכנים שאפשר להזמין",
                "רעיונות לאקססוריז ולתכשיטים",
                "מתנות שימושיות ודקורטיביות לבית או לחדר",
                "רעיונות למתנות מקוריות ויצירתיות"
        };

        String[] searches = {
                "מתנה אישית ומעוצבת ל" + recipient,
                "חוויה מיוחדת מתנה ל" + recipient + " ב" + city,
                "מארז מתנה ל" + recipient,
                "תכשיטים ואקססוריז מתנה ל" + recipient,
                "מתנות לחדר ולבית",
                "ספרים ומתנות יצירתיות ל" + recipient
        };

        for (int i = 0; i < titles.length; i++) {
            String query = searches[i] + " עד " + budget + " שקל";

            gifts.add(new OnlineGift(
                    "gift_" + Integer.toHexString(query.hashCode()),
                    titles[i],
                    descriptions[i],
                    query
            ));
        }

        return gifts;
    }
}