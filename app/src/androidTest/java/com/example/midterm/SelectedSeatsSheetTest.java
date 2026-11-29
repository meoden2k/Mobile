package com.example.midterm;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static com.example.midterm.SeatMapToolsTest.rotate;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

@RunWith(AndroidJUnit4.class)
public class SelectedSeatsSheetTest {
    @Test
    public void locateAndRemoveStayInSyncWithTheMapAndTotal() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            assertSelection(scenario, 2, 220_000);
            openSheet(scenario);
            onView(withContentDescription("Định vị ghế H08. VIP · " + format(110_000)))
                    .perform(click());
            waitForSheetState(scenario, BottomSheetBehavior.STATE_COLLAPSED);

            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                // The center of the map viewport is where the sheet positioned H08.
                new CinemaMapGestureTest.TouchInput(map).tap(177f, 235.5f);
            });
            assertSelection(scenario, 1, 110_000);
            openSheet(scenario);
            onView(withContentDescription("Bỏ ghế H09")).perform(click());
            assertSelection(scenario, 0, 0);
            onView(withId(R.id.seat_sheet_empty)).check(matches(isDisplayed()));

            scenario.recreate();
            assertSelection(scenario, 0, 0);
        }
    }

    @Test
    public void expandedSheetLeavesMapVisibleAndScrollsLongSelection() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                int added = 0;
                for (Seat seat : map.seats()) {
                    if (!seat.booked && seat.type == Seat.Type.STANDARD) {
                        map.onMapTap(seat.left + 7f, seat.top + 7f);
                        if (++added == 20) {
                            break;
                        }
                    }
                }
            });
            assertSelection(scenario, 22, 1_820_000);
            openSheet(scenario);
            scenario.onActivity(activity -> {
                View coordinator = activity.findViewById(R.id.seat_coordinator);
                View sheet = activity.findViewById(R.id.selected_seats_sheet);
                View map = activity.findViewById(R.id.cinema_map);
                assertTrue(sheet.getTop() >= coordinator.getHeight() / 2);
                assertTrue(sheet.getTop() < map.getBottom());
            });
            onView(withId(R.id.selected_seat_list)).perform(swipeUp());
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.selected_seat_list);
                LinearLayoutManager layout = (LinearLayoutManager) list.getLayoutManager();
                assertTrue(layout.findFirstVisibleItemPosition() > 0);
            });
        }
    }

    static void assertSelection(ActivityScenario<MainActivity> scenario, int count, int total) {
        scenario.onActivity(activity -> {
            CinemaMapView map = activity.findViewById(R.id.cinema_map);
            TextView countView = activity.findViewById(R.id.seat_sheet_count);
            TextView totalView = activity.findViewById(R.id.seat_sheet_total);
            assertEquals(activity.getString(R.string.cinema_content_description, 154, count),
                    map.getContentDescription().toString());
            assertEquals(activity.getString(R.string.seat_sheet_count, count),
                    countView.getText().toString());
            assertEquals(activity.getString(R.string.seat_sheet_total, format(total)),
                    totalView.getText().toString());
        });
    }

    static void openSheet(ActivityScenario<MainActivity> scenario) {
        onView(withId(R.id.seat_sheet_header)).perform(click());
        waitForSheetState(scenario, BottomSheetBehavior.STATE_EXPANDED);
    }

    static void waitForSheetState(ActivityScenario<MainActivity> scenario, int state) {
        AtomicBoolean reached = new AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 8_000L;
        while (SystemClock.uptimeMillis() < deadline) {
            scenario.onActivity(activity -> {
                View sheet = activity.findViewById(R.id.selected_seats_sheet);
                reached.set(BottomSheetBehavior.from(sheet).getState() == state);
            });
            if (reached.get()) {
                return;
            }
            SystemClock.sleep(50L);
        }
        fail("Bottom Sheet did not reach state " + state);
    }

    static String format(int amount) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN")).format(amount);
    }
}
