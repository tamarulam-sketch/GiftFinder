package com.example.myprojectb;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

/**
 * אחראית לשמירה, שליפה ומחיקה של מתנות מועדפות.
 * הנתונים נשמרים ב-SharedPreferences בפורמט JSON בעזרת Gson.
 */
public class FavoriteManager {

    private static final String PREFS_NAME = "GiftlyPreferences";
    private static final String FAVORITES_KEY = "favorites";

    private static ArrayList<OnlineGift> loadFavorites(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        String json = prefs.getString(FAVORITES_KEY, "");

        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<ArrayList<OnlineGift>>() {}.getType();

        ArrayList<OnlineGift> favorites = new Gson().fromJson(json, type);

        return favorites == null ? new ArrayList<>() : favorites;
    }

    private static void saveFavorites(Context context, ArrayList<OnlineGift> favorites) {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        String json = new Gson().toJson(favorites);
        prefs.edit().putString(FAVORITES_KEY, json).apply();
    }

    public static void addFavorite(Context context, OnlineGift gift) {
        ArrayList<OnlineGift> favorites = loadFavorites(context);

        if (!isFavorite(context, gift.getId())) {
            favorites.add(gift);
            saveFavorites(context, favorites);
        }
    }

    public static void removeFavorite(Context context, String giftId) {
        ArrayList<OnlineGift> favorites = loadFavorites(context);

        for (int i = favorites.size() - 1; i >= 0; i--) {
            if (favorites.get(i).getId().equals(giftId)) {
                favorites.remove(i);
            }
        }

        saveFavorites(context, favorites);
    }

    public static boolean isFavorite(Context context, String giftId) {
        ArrayList<OnlineGift> favorites = loadFavorites(context);

        for (OnlineGift gift : favorites) {
            if (gift.getId().equals(giftId)) {
                return true;
            }
        }

        return false;
    }

    public static ArrayList<OnlineGift> getFavorites(Context context) {
        return loadFavorites(context);
    }
}