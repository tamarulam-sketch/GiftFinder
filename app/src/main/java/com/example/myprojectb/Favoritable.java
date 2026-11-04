package com.example.myprojectb;

import android.content.Context;

/**
 * ממשק שמגדיר פעולות שכל אובייקט שניתן לשמור כמועדף צריך לתמוך בהן.
 */
public interface Favoritable {
    void addToFavorites(Context context);
    void removeFromFavorites(Context context);
    boolean isFavorite(Context context);
}