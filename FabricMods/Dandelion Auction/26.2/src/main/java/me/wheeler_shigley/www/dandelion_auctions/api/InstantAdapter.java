package me.wheeler_shigley.www.dandelion_auctions.api;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class InstantAdapter implements JsonSerializer<Instant>, JsonDeserializer<Instant> {
    private static final String FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    @Override
    public JsonElement serialize(
        Instant src,
        Type typeOfSrc,
        JsonSerializationContext context
    ) {
        DateTimeFormatter formatter = DateTimeFormatter
            .ofPattern(FORMAT)
            .withZone( ZoneId.systemDefault() )
        ;
        return new JsonPrimitive( formatter.format(src) );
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
