package example.oath.com.nytimessearch.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.HashSet;
import java.util.Set;

import example.oath.com.nytimessearch.R;
import example.oath.com.nytimessearch.databinding.DialogFiltersBinding;
import example.oath.com.nytimessearch.models.Filters;
import example.oath.com.nytimessearch.models.SortOrder;
import example.oath.com.nytimessearch.viewmodels.SearchViewModel;

/** Modal overlay for editing the search {@link Filters}. */
public class EditFilterDialogFragment extends DialogFragment {

    private static final String TAG_DATE_PICKER = "fragment_datepicker";
    private static final String STATE_BEGIN_DATE = "begin_date";

    private DialogFiltersBinding binding;
    private SearchViewModel viewModel;
    @Nullable
    private LocalDate beginDate;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(SearchViewModel.class);
        binding = DialogFiltersBinding.inflate(getLayoutInflater());
        Filters filters = viewModel.getFilters();

        if (savedInstanceState == null) {
            beginDate = filters.beginDate();
        } else if (savedInstanceState.containsKey(STATE_BEGIN_DATE)) {
            beginDate = LocalDate.ofEpochDay(savedInstanceState.getLong(STATE_BEGIN_DATE));
        }
        showBeginDate();
        binding.btnBeginDate.setOnClickListener(v -> showDatePicker());
        binding.btnClearDate.setOnClickListener(v -> {
            beginDate = null;
            showBeginDate();
        });

        // Checked states changed by the user are restored by the dialog after rotation.
        binding.toggleSortOrder.check(switch (filters.sortOrder()) {
            case RELEVANCE -> R.id.btnSortRelevance;
            case NEWEST -> R.id.btnSortNewest;
            case OLDEST -> R.id.btnSortOldest;
        });
        binding.checkboxArts.setChecked(filters.newsDesks().contains(getString(R.string.news_desk_arts)));
        binding.checkboxFashion.setChecked(filters.newsDesks().contains(getString(R.string.news_desk_fashion)));
        binding.checkboxSports.setChecked(filters.newsDesks().contains(getString(R.string.news_desk_sports)));

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.filters_title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.save, (dialog, which) -> saveFilters())
                .setNegativeButton(android.R.string.cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        // A date picker that was open across a configuration change has lost its listener.
        if (getChildFragmentManager().findFragmentByTag(TAG_DATE_PICKER)
                instanceof MaterialDatePicker<?> picker) {
            listenTo(picker);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (beginDate != null) {
            outState.putLong(STATE_BEGIN_DATE, beginDate.toEpochDay());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showBeginDate() {
        binding.btnBeginDate.setText(beginDate == null
                ? getString(R.string.any_date)
                : beginDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)));
        binding.btnClearDate.setVisibility(beginDate == null ? View.GONE : View.VISIBLE);
    }

    private void showDatePicker() {
        // MaterialDatePicker works in UTC milliseconds at the start of the selected day.
        LocalDate initial = beginDate != null ? beginDate : LocalDate.now();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pick_begin_date)
                .setSelection(initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setValidator(DateValidatorPointBackward.now())
                        .build())
                .build();
        listenTo(picker);
        picker.show(getChildFragmentManager(), TAG_DATE_PICKER);
    }

    private void listenTo(MaterialDatePicker<?> picker) {
        picker.addOnPositiveButtonClickListener(selection -> {
            beginDate = Instant.ofEpochMilli((Long) selection).atZone(ZoneOffset.UTC).toLocalDate();
            showBeginDate();
        });
    }

    private void saveFilters() {
        int checkedSort = binding.toggleSortOrder.getCheckedButtonId();
        SortOrder sortOrder = checkedSort == R.id.btnSortNewest ? SortOrder.NEWEST
                : checkedSort == R.id.btnSortOldest ? SortOrder.OLDEST
                : SortOrder.RELEVANCE;

        Set<String> newsDesks = new HashSet<>();
        if (binding.checkboxArts.isChecked()) {
            newsDesks.add(getString(R.string.news_desk_arts));
        }
        if (binding.checkboxFashion.isChecked()) {
            newsDesks.add(getString(R.string.news_desk_fashion));
        }
        if (binding.checkboxSports.isChecked()) {
            newsDesks.add(getString(R.string.news_desk_sports));
        }

        viewModel.setFilters(new Filters(beginDate, sortOrder, newsDesks));
    }
}
