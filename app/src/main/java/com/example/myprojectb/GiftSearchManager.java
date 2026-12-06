package com.example.myprojectb;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.UUID;

/**
 * אחראית על חיבור ל-Gemini ועל יצירת הצעות מתנה.
 */
public class GiftSearchManager {

    public interface GiftSearchCallback {
        void onSuccess(ArrayList<OnlineGift> gifts);
        void onError(String message);
    }

    public void searchGifts(
            GiftSearchCriteria criteria,
            GiftSearchCallback callback) {

        try {

            // יצירת מודל Gemini באמצעות Firebase
            GenerativeModel ai =
                    FirebaseAI.getInstance(
                            GenerativeBackend.googleAI()
                    ).generativeModel("gemini-4-hydrogen");

            GenerativeModelFutures model =
                    GenerativeModelFutures.from(ai);

            // בניית הבקשה ל-Gemini
            String prompt = buildPrompt(criteria);

            Content content = new Content.Builder().addText(prompt).build();

            // שליחת הבקשה
            ListenableFuture<GenerateContentResponse> future = model.generateContent(content);

            // קבלת התשובה באופן אסינכרוני
            Futures.addCallback(future,
                    new FutureCallback<GenerateContentResponse>() {

                        @Override
                        public void onSuccess(GenerateContentResponse response) {

                            try {

                                String responseText = response.getText();

                                if (responseText == null || responseText.trim().isEmpty()) {

                                    callback.onError("לא התקבלו הצעות מ-Gemini");
                                    return;
                                }

                                ArrayList<OnlineGift> gifts = parseGifts(responseText);

                                if (gifts.isEmpty()) {callback.onError("לא נמצאו הצעות תקינות");
                                    return;
                                }

                                callback.onSuccess(gifts);

                            } catch (Exception e) {

                                callback.onError("שגיאה בעיבוד התשובה מ-Gemini");
                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {

                            callback.onError("החיבור ל-Gemini נכשל: " + t.getMessage());
                        }
                    },
                    MoreExecutors.directExecutor()
            );

        } catch (Exception e) {

            callback.onError("לא הצלחנו להפעיל את Gemini: " + e.getMessage());
        }
    }

    /**
     * בניית הטקסט שנשלח ל-Gemini.
     */
    private String buildPrompt(GiftSearchCriteria criteria) {

        return "אתה עוזר אישי למציאת מתנות באפליקציית Giftly.\n" +

                "הצע בדיוק 6 רעיונות שונים למתנות.\n\n" +

                "פרטי החיפוש:\n" +

                "שם המשתמשת: " + safe(criteria.getName()) + "\n" +

                "עיר: " + safe(criteria.getCity()) + "\n" +

                "תקציב מקסימלי: " +
                criteria.getBudget() + " שקלים\n" +

                "עבור מי המתנה: " +
                safe(criteria.getForWho()) + "\n\n" +

                "ההצעות חייבות להתאים לאדם ולתקציב.\n" +

                "אל תמציא חנויות, מלאי או מחירים מדויקים.\n" +

                "כתוב בעברית.\n\n" +

                "החזר אך ורק JSON תקין, ללא Markdown " +
                "וללא טקסט נוסף.\n\n" +

                "מבנה התשובה:\n" +

                "[\n" +
                "  {\n" +
                "    \"title\": \"שם המתנה\",\n" +
                "    \"description\": \"תיאור המתנה\",\n" +
                "    \"searchQuery\": \"מילות חיפוש בגוגל\"\n" +
                "  }\n" +
                "]";
    }

    /**
     * המרת התשובה של Gemini לרשימת OnlineGift.
     */
    private ArrayList<OnlineGift> parseGifts(
            String responseText) throws Exception {

        String cleaned = responseText.trim();

        // הסרת סימוני Markdown אם Gemini הוסיף אותם
        if (cleaned.startsWith("```")) {

            cleaned = cleaned.replaceFirst(
                    "^```(?:json)?\\s*", ""
            );

            cleaned = cleaned.replaceFirst(
                    "\\s*```$", ""
            );
        }

        JSONArray jsonArray = new JSONArray(cleaned);

        ArrayList<OnlineGift> gifts = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {

            JSONObject item = jsonArray.getJSONObject(i);

            String title = item.optString("title", "").trim();

            String description =
                    item.optString("description", "").trim();

            String searchQuery =
                    item.optString("searchQuery", "").trim();

            if (!title.isEmpty() && !searchQuery.isEmpty()) {

                if (description.isEmpty()) {
                    description = "רעיון למתנה מיוחדת";
                }

                OnlineGift gift = new OnlineGift(
                        UUID.randomUUID().toString(),
                        title,
                        description,
                        searchQuery
                );

                gifts.add(gift);
            }
        }

        return gifts;
    }

    private String safe(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "לא צוין";
        }

        return value.trim();
    }
}
