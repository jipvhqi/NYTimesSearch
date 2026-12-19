package example.oath.com.nytimessearch.interfaces;

import example.oath.com.nytimessearch.models.SearchResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NYTimesService {

    String BASE_URL = "https://api.nytimes.com/";

    /** Null parameters are left out of the request. */
    @GET("svc/search/v2/articlesearch.json")
    Call<SearchResponse> searchArticles(@Query("api-key") String apiKey,
                                        @Query("q") String keyword,
                                        @Query("begin_date") String beginDate,
                                        @Query("sort") String sortBy,
                                        @Query("fq") String filterQuery,
                                        @Query("page") int page);
}
