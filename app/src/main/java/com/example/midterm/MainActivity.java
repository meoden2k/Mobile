package com.example.midterm;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private static final String SELECTED_SEATS_KEY = "selectedSeatIds";

    private final Set<String> selectedSeatIds = new HashSet<>();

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

        CinemaMapView seatMap = findViewById(R.id.cinema_map);
        ArrayList<String> restored = savedInstanceState == null ? null
                : savedInstanceState.getStringArrayList(SELECTED_SEATS_KEY);
        selectedSeatIds.addAll(restored != null ? restored : Arrays.asList("H08", "H09"));
        seatMap.setSelectedSeatIds(selectedSeatIds);
        seatMap.setOnSeatTapListener(seat -> {
            if (!selectedSeatIds.remove(seat.id)) {
                selectedSeatIds.add(seat.id);
            }
            seatMap.setSelectedSeatIds(selectedSeatIds);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(SELECTED_SEATS_KEY, new ArrayList<>(selectedSeatIds));
    }
}
