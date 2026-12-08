package me.wheeler_shigley.www.dandelion_auctions.api.configuration;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

public class InstantAdapter implements JsonSerializer<Instant>, JsonDeserializer<Instant> {
    @Override
    public JsonElement serialize(
        Instant src,
        Type typeOfSrc,
        JsonSerializationContext context
    ) {
        return new JsonPrimitive( DateTimeFormatter.ISO_INSTANT.format(src) );
    }

    @Override
    public Instant deserialize(
        JsonElement json,
        Type typeOfT,
        JsonDeserializationContext context
    ) throws JsonParseException {
        return Instant.parse( json.getAsString() );
    }
}
