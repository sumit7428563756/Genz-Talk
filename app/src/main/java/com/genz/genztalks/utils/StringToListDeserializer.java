package com.genz.genztalks.utils;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StringToListDeserializer implements JsonDeserializer<List<String>> {

    @Override
    public List<String> deserialize(JsonElement json,
                                    Type typeOfT,
                                    JsonDeserializationContext context)
            throws JsonParseException {

        List<String> list = new ArrayList<>();

        if (json.isJsonArray()) {
            // Normal case
            for (JsonElement element : json.getAsJsonArray()) {
                list.add(element.getAsString());
            }
        } else if (json.isJsonPrimitive()) {
            // String case (your API case)
            String jsonString = json.getAsString();
            try {
                JsonArray array = JsonParser.parseString(jsonString).getAsJsonArray();
                for (JsonElement element : array) {
                    list.add(element.getAsString());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return list;
    }
}