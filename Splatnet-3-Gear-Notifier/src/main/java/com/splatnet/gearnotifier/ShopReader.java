package com.splatnet.gearnotifier;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

/**
 * Gets the current SplatNet shop gear from splatoon3.ink.
 * Data source: https://splatoon3.ink (thanks to Matt Isenhower)
 */
public class ShopReader {

    // Downloads the JSON text from the web.
    public static String download(String url, String userAgent) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
        //the request is made using the parameters so we.   
                .uri(URI.create(url))
                .header("User-Agent", userAgent)
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new Exception("Shop request failed: HTTP " + response.statusCode());
        }
        return response.body();
    }

    // Turns the JSON text into a list of GearItem.
    public static ArrayList<GearItem> parse(String json) throws Exception {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject data = root.getAsJsonObject("data");
        if (data == null || data.getAsJsonObject("gesotown") == null) {
            throw new Exception("Unexpected shop JSON: could not find data.gesotown");
        }
        JsonObject gesotown = data.getAsJsonObject("gesotown");

        ArrayList<GearItem> items = new ArrayList<GearItem>();

        // The daily drop (one brand's gear for the day)
        JsonObject pickupBrand = gesotown.getAsJsonObject("pickupBrand");
        if (pickupBrand != null) {
            addItems(pickupBrand.getAsJsonArray("brandGears"), "Daily Drop", items);
        }

        // The rotating limited gear
        addItems(gesotown.getAsJsonArray("limitedGears"), "Limited", items);

        return items;
    }

    // Downloads and parses in one step.
    public static ArrayList<GearItem> read(String url, String userAgent) throws Exception {
        return parse(download(url, userAgent));
    }

    // Goes through one JSON array of shop entries and adds each as a GearItem.
    private static void addItems(JsonArray array, String section, ArrayList<GearItem> items) {
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonObject entry = array.get(i).getAsJsonObject();
            JsonObject gear = entry.getAsJsonObject("gear");
            if (gear == null) {
                continue;
            }

            String id = getText(gear, "__splatoon3ink_id");
            if (id.equals("")) {
                id = getText(gear, "id");
            }
            String name = getText(gear, "name");
            String type = getText(gear, "__typename");
            String brand = getText(gear.getAsJsonObject("brand"), "name");
            String ability = getText(gear.getAsJsonObject("primaryGearPower"), "name");

            int price = 0;
            if (entry.has("price") && !entry.get("price").isJsonNull()) {
                price = entry.get("price").getAsInt();
            }

            items.add(new GearItem(id, name, brand, type, ability, price, section));
        }
    }

    // Safely reads a text value (trimmed, because some gear names have a trailing space);
    // gives "" if the object or key is missing.
    private static String getText(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return "";
        }
        return obj.get(key).getAsString().trim();
    }
}
