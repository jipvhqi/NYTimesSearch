package example.oath.com.nytimessearch.models;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;

/**
 * Reduces an article's {@code multimedia} value to a single image URL.
 *
 * <p>The API has served two shapes: an array of renditions with site-relative URLs
 * ({@code [{"url": "images/..."}]}), and a single object with absolute URLs
 * ({@code {"default": {"url": "https://..."}, "thumbnail": {...}}}). Both are accepted.
 */
final class ThumbnailDeserializer implements JsonDeserializer<String> {

    private static final String IMAGE_HOST = "https://static01.nyt.com/";

    @Override
    public String deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        if (json.isJsonArray()) {
            for (JsonElement rendition : json.getAsJsonArray()) {
                String url = url(rendition);
                if (url != null) {
                    return url;
                }
            }
            return null;
        }
        if (json.isJsonObject()) {
            JsonObject multimedia = json.getAsJsonObject();
            String url = url(multimedia.get("default"));
            return url != null ? url : url(multimedia.get("thumbnail"));
        }
        return null;
    }

    private static String url(JsonElement rendition) {
        if (rendition == null || !rendition.isJsonObject()) {
            return null;
        }
        JsonElement url = rendition.getAsJsonObject().get("url");
        if (url == null || !url.isJsonPrimitive() || url.getAsString().isBlank()) {
            return null;
        }
        String value = url.getAsString();
        if (value.startsWith("https://")) {
            return value;
        }
        if (value.startsWith("http://")) {
            return "https://" + value.substring("http://".length());
        }
        return IMAGE_HOST + (value.startsWith("/") ? value.substring(1) : value);
    }
}
