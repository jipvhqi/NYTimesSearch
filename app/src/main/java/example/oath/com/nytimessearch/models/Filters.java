package example.oath.com.nytimessearch.models;

import androidx.annotation.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Advanced search options.
 *
 * @param beginDate only articles published on or after this date, or null for any date
 * @param newsDesks news desks to restrict results to; empty for all desks
 */
public record Filters(@Nullable LocalDate beginDate, SortOrder sortOrder, Set<String> newsDesks) {

    public static final Filters NONE = new Filters(null, SortOrder.RELEVANCE, Set.of());

    public Filters {
        newsDesks = Set.copyOf(newsDesks);
    }

    /** Value of the API's {@code begin_date} parameter (yyyyMMdd), or null. */
    @Nullable
    public String beginDateParam() {
        return beginDate == null ? null : beginDate.format(DateTimeFormatter.BASIC_ISO_DATE);
    }

    /** Value of the API's {@code fq} parameter, e.g. {@code news_desk:("Arts" "Sports")}, or null. */
    @Nullable
    public String filterQuery() {
        if (newsDesks.isEmpty()) {
            return null;
        }
        return newsDesks.stream()
                .sorted()
                .map(desk -> '"' + desk + '"')
                .collect(Collectors.joining(" ", "news_desk:(", ")"));
    }
}
