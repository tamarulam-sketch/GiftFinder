package com.example.myprojectb;

import android.content.Context;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * מתנה שאפשר לחפש באינטרנט.
 */
public class OnlineGift extends Gift {

    public OnlineGift() {
        super();
    }

    public OnlineGift(String id, String title, String description, String searchQuery) {
        super(id, title, description, searchQuery);
    }

    @Override
    public String getSearchUrl() {
        try {
            String encoded = URLEncoder.encode(searchQuery, StandardCharsets.UTF_8.name());
            return "https://www.google.com/search?q=" + encoded;
        } catch (Exception e) {
            return "https://www.google.com/";
        }
    }

    @Override
    public void addToFavorites(Context context) {
        FavoriteManager.addFavorite(context, this);
    }

    @Override
    public void removeFromFavorites(Context context) {
        FavoriteManager.removeFavorite(context, id);
    }

    @Override
    public boolean isFavorite(Context context) {
        return FavoriteManager.isFavorite(context, id);
    }
}