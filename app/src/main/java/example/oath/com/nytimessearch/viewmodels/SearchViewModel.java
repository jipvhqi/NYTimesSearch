package example.oath.com.nytimessearch.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import example.oath.com.nytimessearch.BuildConfig;
import example.oath.com.nytimessearch.interfaces.NYTimesService;
import example.oath.com.nytimessearch.models.Article;
import example.oath.com.nytimessearch.models.Filters;
import example.oath.com.nytimessearch.models.SearchResponse;
import example.oath.com.nytimessearch.utils.NetworkChecker;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Holds the current search, its filters and the pages of results loaded so far. */
public class SearchViewModel extends AndroidViewModel {

    public enum Status {
        /** Results are up to date; more pages may be available. */
        IDLE,
        LOADING,
        /** Every result for the current search has been loaded. */
        END_REACHED,
        OFFLINE,
        MISSING_API_KEY,
        INVALID_API_KEY,
        RATE_LIMITED,
        FAILED;

        public boolean isError() {
            return ordinal() >= OFFLINE.ordinal();
        }
    }

    public record UiState(List<Article> articles, Status status) {
    }

    private static final String TAG = "SearchViewModel";
    /** The API serves at most pages 0-100, ten articles each. */
    private static final int LAST_PAGE = 100;

    private final NYTimesService service = new Retrofit.Builder()
            .baseUrl(NYTimesService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NYTimesService.class);

    private final MutableLiveData<UiState> uiState =
            new MutableLiveData<>(new UiState(List.of(), Status.IDLE));

    private String query = "";
    private Filters filters = Filters.NONE;
    private int nextPage;
    private Call<SearchResponse> inFlight;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        loadNextPage();
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public String getQuery() {
        return query;
    }

    public Filters getFilters() {
        return filters;
    }

    public void search(String newQuery) {
        query = newQuery.trim();
        restart();
    }

    public void setFilters(Filters newFilters) {
        if (!newFilters.equals(filters)) {
            filters = newFilters;
            restart();
        }
    }

    /** Loads the next page of the current search unless one is loading or none are left. */
    public void loadNextPage() {
        Status status = uiState.getValue().status();
        if (status == Status.LOADING || status == Status.END_REACHED) {
            return;
        }
        if (BuildConfig.NYT_API_KEY.isEmpty()) {
            setStatus(Status.MISSING_API_KEY);
            return;
        }
        if (!NetworkChecker.isOnline(getApplication())) {
            setStatus(Status.OFFLINE);
            return;
        }

        setStatus(Status.LOADING);
        Call<SearchResponse> call = service.searchArticles(
                BuildConfig.NYT_API_KEY,
                query.isEmpty() ? null : query,
                filters.beginDateParam(),
                filters.sortOrder().apiValue(),
                filters.filterQuery(),
                nextPage);
        inFlight = call;
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<SearchResponse> call,
                                   @NonNull Response<SearchResponse> response) {
                if (call != inFlight) {
                    return;
                }
                inFlight = null;
                SearchResponse body = response.body();
                if (!response.isSuccessful() || body == null) {
                    Log.w(TAG, "Search failed with HTTP " + response.code());
                    setStatus(switch (response.code()) {
                        case 401, 403 -> Status.INVALID_API_KEY;
                        case 429 -> Status.RATE_LIMITED;
                        default -> Status.FAILED;
                    });
                    return;
                }
                List<Article> page = body.articles();
                List<Article> all = new ArrayList<>(uiState.getValue().articles());
                all.addAll(page);
                boolean endReached = page.isEmpty() || nextPage == LAST_PAGE;
                nextPage++;
                uiState.setValue(new UiState(List.copyOf(all),
                        endReached ? Status.END_REACHED : Status.IDLE));
            }

            @Override
            public void onFailure(@NonNull Call<SearchResponse> call, @NonNull Throwable t) {
                if (call != inFlight) {
                    return;
                }
                inFlight = null;
                Log.w(TAG, "Search failed", t);
                setStatus(Status.FAILED);
            }
        });
    }

    @Override
    protected void onCleared() {
        cancelInFlight();
    }

    private void restart() {
        cancelInFlight();
        nextPage = 0;
        uiState.setValue(new UiState(List.of(), Status.IDLE));
        loadNextPage();
    }

    private void cancelInFlight() {
        if (inFlight != null) {
            inFlight.cancel();
            inFlight = null;
        }
    }

    private void setStatus(Status status) {
        uiState.setValue(new UiState(uiState.getValue().articles(), status));
    }
}
