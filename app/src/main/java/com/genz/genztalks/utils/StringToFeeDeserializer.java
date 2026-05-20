package com.genz.genztalks.utils;

import com.genz.genztalks.model.data.FeeData;
import com.google.gson.*;
import java.lang.reflect.Type;

public class StringToFeeDeserializer implements JsonDeserializer<FeeData> {

    @Override
    public FeeData deserialize(JsonElement json,
                               Type typeOfT,
                               JsonDeserializationContext context)
            throws JsonParseException {

        if (json.isJsonPrimitive()) {

            String jsonString = json.getAsString();

            try {
                return new Gson().fromJson(jsonString, FeeData.class);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        return new Gson().fromJson(json, FeeData.class);
    }
}