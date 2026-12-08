package com.example.myprojectb;

import java.util.List;
import com.google.firebase.ai.type.Candidate;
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
import com.google.firebase.ai.type.GoogleSearch;
import com.google.firebase.ai.type.GroundingChunk;
import com.google.firebase.ai.type.GroundingMetadata;
import com.google.firebase.ai.type.Tool;
import com.google.firebase.ai.type.WebGroundingChunk;
import com.google.firebase.ai.type.RequestOptions;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Arrays;

public class GiftInfoSearchManager {

    public interface GiftInfoCallback {
        void onSuccess(ArrayList<GiftShop> shops, String searchHtml, ArrayList<GiftSource> sources);
        void onError(String message);
    }

    public void searchShops(String giftTitle, String description, String city, int budget, GiftInfoCallback callback) {

        try {
            GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI()).generativeModel(
                    "gemini-4-hydrogen", null, null,
                    Arrays.asList(Tool.googleSearch(new GoogleSearch())),
                    null, null, new RequestOptions()
            );

            GenerativeModelFutures model = GenerativeModelFutures.from(ai);

            String prompt = buildPrompt(giftTitle, description, city, budget);
            Content content = new Content.Builder().addText(prompt).build();

            ListenableFuture<GenerateContentResponse> future = model.generateContent(content);

            Futures.addCallback(future, new FutureCallback<GenerateContentResponse>() {

                @Override
                public void onSuccess(GenerateContentResponse response) {

                    try {
                        String responseText = response.getText();

                        if (responseText == null || responseText.trim().isEmpty()) {
                            callback.onError("לא התקבל מידע מ-Gemini");
                            return;
                        }

                        ArrayList<GiftShop> shops = parseShops(responseText);

                        String searchHtml = null;
                        ArrayList<GiftSource> sources = new ArrayList<>();

                        List<Candidate> candidates = response.getCandidates();

                        if (candidates != null && !candidates.isEmpty()) {

                            GroundingMetadata metadata =
                                    candidates.get(0).getGroundingMetadata();

                            if (metadata != null) {

                                if (metadata.getSearchEntryPoint() != null) {
                                    searchHtml = metadata.getSearchEntryPoint().getRenderedContent();
                                }

                                if (metadata.getGroundingChunks() != null) {

                                    for (GroundingChunk chunk : metadata.getGroundingChunks()) {

                                        WebGroundingChunk web = chunk.getWeb();

                                        if (web != null) {

                                            String uri = web.getUri();

                                            if (uri != null && !uri.isEmpty()) {

                                                String title = web.getTitle() == null
                                                        ? "מקור מידע"
                                                        : web.getTitle();

                                                sources.add(new GiftSource(title, uri));
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        callback.onSuccess(shops, searchHtml, sources);

                    } catch (Exception e) {
                        callback.onError("שגיאה בעיבוד פרטי החנויות: " + e.getMessage());
                    }
                }

                @Override
                public void onFailure(Throwable t) {
                    callback.onError("החיפוש נכשל: " + t.getMessage());
                }

            }, MoreExecutors.directExecutor());

        } catch (Exception e) {
            callback.onError("לא הצלחנו להפעיל את החיפוש: " + e.getMessage());
        }
    }

    private String buildPrompt(String giftTitle, String description, String city, int budget) {

        return "אתה עוזר קניות של אפליקציית Giftly. השתמש בכלי Google Search כדי לחפש מידע עדכני על המתנה.\n" +
                "שם המתנה: " + giftTitle + "\n" +
                "תיאור: " + description + "\n" +
                "עיר: " + city + "\n" +
                "תקציב: " + budget + " שקלים.\n\n" +
                "מצא עד 5 חנויות רלוונטיות שבהן ניתן לרכוש את המתנה או מוצר דומה.\n" +
                "העדף חנויות באזור העיר שצוינה, ואם אין מספיק תוצאות הצע גם חנויות מקוונות.\n" +
                "אל תמציא שמות חנויות, כתובות, מחירים או כתובות אתרים.\n" +
                "אם פרט מסוים לא נמצא, השאר אותו כמחרוזת ריקה.\n" +
                "המחיר צריך להיות מחיר שפורסם במקור. אם לא נמצא מחיר, השאר ריק.\n" +
                "websiteUrl צריך להיות כתובת אתר אמיתית שנמצאה בחיפוש.\n" +
                "אם לא נמצאו חנויות אמינות, החזר מערך ריק.\n\n" +
                "החזר אך ורק JSON תקין ללא Markdown וללא טקסט נוסף:\n" +
                "{\"shops\":[{\"name\":\"שם החנות\",\"address\":\"כתובת\",\"price\":\"מחיר\",\"websiteUrl\":\"כתובת אתר\"}]}";
    }

    private ArrayList<GiftShop> parseShops(String responseText) throws Exception {

        String cleaned = responseText.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }

        JSONObject jsonObject = new JSONObject(cleaned);

        JSONArray jsonArray = jsonObject.optJSONArray("shops");

        ArrayList<GiftShop> shops = new ArrayList<>();

        if (jsonArray == null) return shops;

        for (int i = 0; i < jsonArray.length(); i++) {

            JSONObject item = jsonArray.getJSONObject(i);

            String name = item.optString("name", "").trim();
            String address = item.optString("address", "").trim();
            String price = item.optString("price", "").trim();
            String websiteUrl = item.optString("websiteUrl", "").trim();

            if (!name.isEmpty()) {
                shops.add(new GiftShop(name, address, price, websiteUrl));
            }
        }

        return shops;
    }
}
