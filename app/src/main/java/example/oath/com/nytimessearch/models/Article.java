package example.oath.com.nytimessearch.models;

import androidx.annotation.Nullable;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;

import java.util.Objects;

/** One search result. Populated reflectively by Gson. */
public final class Article {

    private static final class Headline {
        private String main;
    }

    @SerializedName("web_url")
    private String webUrl;
    private Headline headline;
    @SerializedName("multimedia")
    @JsonAdapter(ThumbnailDeserializer.class)
    private String thumbnailUrl;
    private String snippet;
    @SerializedName("news_desk")
    private String newsDesk;

    public String getWebUrl() {
        return webUrl;
    }

    @Nullable
    public String getHeadline() {
        return headline == null ? null : headline.main;
    }

    @Nullable
    public String getSnippet() {
        return snippet;
    }

    /** The news desk, or null when the article has none (the API reports that as "None" or ""). */
    @Nullable
    public String getNewsDesk() {
        if (newsDesk == null || newsDesk.isBlank() || newsDesk.equalsIgnoreCase("none")) {
            return null;
        }
        return newsDesk;
    }

    /** Absolute image URL, or null when the article has no image. */
    @Nullable
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Article other
                && Objects.equals(webUrl, other.webUrl)
                && Objects.equals(getHeadline(), other.getHeadline())
                && Objects.equals(thumbnailUrl, other.thumbnailUrl)
                && Objects.equals(snippet, other.snippet)
                && Objects.equals(newsDesk, other.newsDesk);
    }

    @Override
    public int hashCode() {
        return Objects.hash(webUrl, getHeadline(), thumbnailUrl, snippet, newsDesk);
    }
}
