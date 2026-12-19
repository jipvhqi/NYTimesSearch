package example.oath.com.nytimessearch.models;

public enum SortOrder {
    RELEVANCE("relevance"),
    NEWEST("newest"),
    OLDEST("oldest");

    private final String apiValue;

    SortOrder(String apiValue) {
        this.apiValue = apiValue;
    }

    /** Value of the API's {@code sort} parameter. */
    public String apiValue() {
        return apiValue;
    }
}
