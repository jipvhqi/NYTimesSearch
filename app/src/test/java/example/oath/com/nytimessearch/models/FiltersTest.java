package example.oath.com.nytimessearch.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Set;

public class FiltersTest {

    @Test
    public void noFilters_sendsNoDateOrFilterQuery() {
        assertNull(Filters.NONE.beginDateParam());
        assertNull(Filters.NONE.filterQuery());
        assertEquals("relevance", Filters.NONE.sortOrder().apiValue());
    }

    @Test
    public void beginDate_isFormattedWithOneBasedZeroPaddedMonth() {
        Filters filters = new Filters(LocalDate.of(2019, 3, 7), SortOrder.NEWEST, Set.of());

        assertEquals("20190307", filters.beginDateParam());
    }

    @Test
    public void newsDesks_areQuotedAndSpaceSeparated() {
        Filters filters = new Filters(null, SortOrder.OLDEST, Set.of("Sports", "Fashion & Style"));

        assertEquals("news_desk:(\"Fashion & Style\" \"Sports\")", filters.filterQuery());
    }
}
