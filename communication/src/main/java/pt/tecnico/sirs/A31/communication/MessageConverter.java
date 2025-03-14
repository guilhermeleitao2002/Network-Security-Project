package pt.tecnico.sirs.A31.communication;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.Instant;

public class MessageConverter {

    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Instant.class, new InstantAdapter()) // Register the Instant adapter
            .create();

    // Convert MessageDTO to JSON
    public static String convertToJson(MessageDTO message) {
        return gson.toJson(message);
    }

    // Convert JSON to MessageDTO
    public static MessageDTO convertFromJson(String json) {
        return gson.fromJson(json, MessageDTO.class);
    }

}
