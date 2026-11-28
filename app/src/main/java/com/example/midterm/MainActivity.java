package com.example.midterm;

import android.graphics.Canvas;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.PopupWindow;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private static final String SELECTED_SEATS_KEY = "selectedSeatIds";
    private static final String FILTER_KEY = "seatFilter";

    private final Set<String> selectedSeatIds = new HashSet<>();
    private SeatFilter filter = SeatFilter.ALL;
    private CinemaMapView seatMap;
    private SelectedSeatsSheet selectedSeatsSheet;
    private Button filterButton;
    private View clearFilterButton;
    private View emptyFilterMessage;
    private PopupWindow legendPopup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(false);
        bars.setAppearanceLightNavigationBars(false);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        seatMap = findViewById(R.id.cinema_map);
        ArrayList<String> restored = savedInstanceState == null ? null
                : savedInstanceState.getStringArrayList(SELECTED_SEATS_KEY);
        selectedSeatIds.addAll(restored != null ? restored : Arrays.asList("H08", "H09"));
        if (savedInstanceState != null) {
            filter = SeatFilter.valueOf(savedInstanceState.getString(FILTER_KEY, filter.name()));
        }

        filterButton = findViewById(R.id.seat_filter_button);
        clearFilterButton = findViewById(R.id.seat_filter_clear);
        emptyFilterMessage = findViewById(R.id.seat_filter_empty);
        filterButton.setOnClickListener(view -> showFilterOptions());
        clearFilterButton.setOnClickListener(view -> applyFilter(SeatFilter.ALL));
        findViewById(R.id.seat_legend_button).setOnClickListener(this::showLegend);
        findViewById(R.id.seat_reset_view).setOnClickListener(view -> seatMap.resetView());

        selectedSeatsSheet = new SelectedSeatsSheet(
                findViewById(R.id.seat_coordinator), findViewById(R.id.selected_seats_sheet),
                this::locateSelectedSeat,
                seat -> {
                    if (selectedSeatIds.remove(seat.id)) {
                        renderSelection();
                    }
                });
        renderSelection();
        seatMap.setOnSeatTapListener(seat -> {
            if (!selectedSeatIds.remove(seat.id)) {
                selectedSeatIds.add(seat.id);
            }
            renderSelection();
        });
    }

    private void renderSelection() {
        renderMapState();
        List<Seat> selection = new ArrayList<>(selectedSeatIds.size());
        for (Seat seat : seatMap.seats()) {
            if (selectedSeatIds.contains(seat.id)) {
                selection.add(seat);
            }
        }
        selectedSeatsSheet.showSelection(selection);
    }

    private void renderMapState() {
        seatMap.setDisplayState(selectedSeatIds, filter);
        filterButton.setText(getString(R.string.seat_filter_label, getString(filter.label)));
        clearFilterButton.setVisibility(filter == SeatFilter.ALL ? View.GONE : View.VISIBLE);
        emptyFilterMessage.setVisibility(seatMap.hasVisibleSeats() ? View.GONE : View.VISIBLE);
    }

    private void applyFilter(SeatFilter newFilter) {
        filter = newFilter;
        renderMapState();
    }

    private void showFilterOptions() {
        SeatFilter[] filters = SeatFilter.values();
        CharSequence[] labels = new CharSequence[filters.length];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = getText(filters[index].label);
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.seat_filter_title)
                .setSingleChoiceItems(labels, filter.ordinal(), (dialog, choice) -> {
                    applyFilter(filters[choice]);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private boolean locateSelectedSeat(Seat seat) {
        if (!selectedSeatIds.contains(seat.id)) {
            return false;
        }
        if (!seatMap.isSeatVisible(seat)) {
            Snackbar.make(findViewById(R.id.seat_coordinator),
                            getString(R.string.seat_filter_hidden, seat.id), Snackbar.LENGTH_LONG)
                    .setAnchorView(findViewById(R.id.selected_seats_sheet))
                    .setAction(R.string.seat_filter_clear, view -> applyFilter(SeatFilter.ALL))
                    .show();
            return false;
        }
        seatMap.focusOnSeat(seat);
        return true;
    }

    private void showLegend(View anchor) {
        if (legendPopup != null && legendPopup.isShowing()) {
            legendPopup.dismiss();
            return;
        }
        View legend = new View(this) {
            @Override
            protected void onDraw(Canvas canvas) {
                seatMap.drawLegendPreview(canvas, getWidth(), getHeight());
            }
        };
        legend.setContentDescription(getText(R.string.cinema_legend_description));
        legend.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        float density = getResources().getDisplayMetrics().density;
        int roomWidth = findViewById(R.id.seat_coordinator).getWidth();
        int width = Math.min(Math.round(310f * density), roomWidth - Math.round(16f * density));
        legendPopup = new PopupWindow(legend, width, Math.round(66f * density), true);
        legendPopup.setBackgroundDrawable(getDrawable(R.drawable.seat_tools_surface));
        legendPopup.setOutsideTouchable(true);
        legendPopup.setElevation(8f * density);
        legendPopup.showAsDropDown(anchor, 0, Math.round(4f * density), Gravity.END);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(SELECTED_SEATS_KEY, new ArrayList<>(selectedSeatIds));
        outState.putString(FILTER_KEY, filter.name());
    }

    @Override
    protected void onDestroy() {
        if (legendPopup != null) {
            legendPopup.dismiss();
        }
        super.onDestroy();
    }
}
