package example.oath.com.nytimessearch.models;

import java.util.List;

/** Envelope of the Article Search API: {@code {"response": {"docs": [...]}}}. */
public final class SearchResponse {

    private Body response;

    private static final class Body {
        private List<Article> docs;
    }

    public List<Article> articles() {
        return response == null || response.docs == null ? List.of() : response.docs;
    }
}
