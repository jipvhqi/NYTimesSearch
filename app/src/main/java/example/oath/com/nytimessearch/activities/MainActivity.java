package example.oath.com.nytimessearch.activities;

import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import example.oath.com.nytimessearch.R;
import example.oath.com.nytimessearch.adapters.ArticleRecyclerAdapter;
import example.oath.com.nytimessearch.databinding.ActivityMainBinding;
import example.oath.com.nytimessearch.fragments.EditFilterDialogFragment;
import example.oath.com.nytimessearch.models.Article;
import example.oath.com.nytimessearch.viewmodels.SearchViewModel;
import example.oath.com.nytimessearch.viewmodels.SearchViewModel.Status;
import example.oath.com.nytimessearch.viewmodels.SearchViewModel.UiState;

public class MainActivity extends AppCompatActivity {

    private static final int SPAN_COUNT = 2;
    /** Start loading the next page when this many items remain below the last visible one. */
    private static final int LOAD_MORE_THRESHOLD = 2 * SPAN_COUNT;

    private ActivityMainBinding binding;
    private SearchViewModel viewModel;
    private ArticleRecyclerAdapter adapter;
    private Snackbar errorSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        setupResults();
        setupMenu();
        binding.btnRetry.setOnClickListener(v -> viewModel.loadNextPage());
        viewModel.getUiState().observe(this, this::render);
    }

    private void setupResults() {
        StaggeredGridLayoutManager layoutManager =
                new StaggeredGridLayoutManager(SPAN_COUNT, StaggeredGridLayoutManager.VERTICAL);
        adapter = new ArticleRecyclerAdapter(this::openArticle);
        binding.rvResults.setLayoutManager(layoutManager);
        binding.rvResults.setAdapter(adapter);

        // Keep the last row clear of the navigation bar while letting the list draw behind it.
        int basePadding = binding.rvResults.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.rvResults, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(),
                    basePadding + bars.bottom);
            return insets;
        });

        binding.rvResults.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                int lastVisible = 0;
                for (int position : layoutManager.findLastVisibleItemPositions(null)) {
                    lastVisible = Math.max(lastVisible, position);
                }
                boolean nearEnd = lastVisible + LOAD_MORE_THRESHOLD >= layoutManager.getItemCount();
                if (nearEnd && viewModel.getUiState().getValue().status() == Status.IDLE) {
                    viewModel.loadNextPage();
                }
            }
        });
    }

    private void setupMenu() {
        addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_activity_main, menu);

                MenuItem searchItem = menu.findItem(R.id.action_search);
                SearchView searchView = (SearchView) searchItem.getActionView();
                searchView.setQueryHint(getString(R.string.hint));
                if (!viewModel.getQuery().isEmpty()) {
                    searchItem.expandActionView();
                    searchView.setQuery(viewModel.getQuery(), false);
                    searchView.clearFocus();
                }
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        viewModel.search(query);
                        searchView.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        return false;
                    }
                });
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_filter) {
                    new EditFilterDialogFragment().show(getSupportFragmentManager(), "fragment_filters");
                    return true;
                }
                return false;
            }
        });
    }

    private void render(UiState state) {
        Status status = state.status();
        boolean empty = state.articles().isEmpty();
        adapter.submitList(state.articles());

        binding.progress.setVisibility(status == Status.LOADING ? View.VISIBLE : View.INVISIBLE);

        // With nothing to show, explain why in place of the list; otherwise keep the list and
        // report a failed "load more" in a snackbar.
        boolean showMessage = empty && status != Status.LOADING && status != Status.IDLE;
        binding.messageGroup.setVisibility(showMessage ? View.VISIBLE : View.GONE);
        if (showMessage) {
            binding.tvMessage.setText(status.isError() ? errorMessage(status) : R.string.no_results);
            binding.btnRetry.setVisibility(isRetryable(status) ? View.VISIBLE : View.GONE);
        }

        if (errorSnackbar != null) {
            errorSnackbar.dismiss();
            errorSnackbar = null;
        }
        if (status.isError() && !empty) {
            errorSnackbar = Snackbar.make(binding.root, errorMessage(status), Snackbar.LENGTH_INDEFINITE);
            if (isRetryable(status)) {
                errorSnackbar.setAction(R.string.retry, v -> viewModel.loadNextPage());
            }
            errorSnackbar.show();
        }
    }

    private static boolean isRetryable(Status status) {
        return status == Status.OFFLINE || status == Status.RATE_LIMITED || status == Status.FAILED;
    }

    @StringRes
    private static int errorMessage(Status status) {
        return switch (status) {
            case OFFLINE -> R.string.error_offline;
            case MISSING_API_KEY -> R.string.error_missing_api_key;
            case INVALID_API_KEY -> R.string.error_invalid_api_key;
            case RATE_LIMITED -> R.string.error_rate_limited;
            default -> R.string.error_failed;
        };
    }

    /** Opens the article in a Chrome Custom Tab with share and email actions. */
    private void openArticle(Article article) {
        String url = article.getWebUrl();
        if (url == null) {
            return;
        }
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject))
                .putExtra(Intent.EXTRA_TEXT, url);
        PendingIntent emailPendingIntent = PendingIntent.getActivity(this, 0, emailIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                .addMenuItem(getString(R.string.email), emailPendingIntent)
                .build();
        try {
            customTabsIntent.launchUrl(this, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            Snackbar.make(binding.root, R.string.no_browser, Snackbar.LENGTH_LONG).show();
        }
    }
}
