package com.example.midterm;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.midterm.SelectedSeatsSheetTest.assertSelection;
import static com.example.midterm.SelectedSeatsSheetTest.format;
import static com.example.midterm.SelectedSeatsSheetTest.openSheet;
import static com.example.midterm.SelectedSeatsSheetTest.waitForSheetState;
import static org.junit.Assert.fail;

@RunWith(AndroidJUnit4.class)
public class SeatMapToolsTest {
    @Test
    public void hiddenSeatStaysSelectedAndCanBeLocatedAfterClearingFilter() {
        Seat seat = CinemaLayout.createDemo().findSeat("H08");
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            selectFilter(R.string.seat_filter_available);
            tapSeat(scenario, seat);
            assertSelection(scenario, 2, 220_000);

            openSheet(scenario);
            locateH08();
            onView(withText("Ghế H08 đang bị ẩn bởi bộ lọc")).check(matches(isDisplayed()));
            waitForSheetState(scenario, BottomSheetBehavior.STATE_EXPANDED);
            onView(withId(com.google.android.material.R.id.snackbar_action)).perform(click());
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Tất cả")));
            assertSelection(scenario, 2, 220_000);
            locateH08();
            waitForSheetState(scenario, BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    @Test
    public void legendOpensAndEmptyFilterCanBeCleared() {
        CinemaLayout cinema = CinemaLayout.createDemo();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.seat_legend_button)).perform(click());
            onView(withContentDescription(R.string.cinema_legend_description))
                    .check(matches(isDisplayed()));
            pressBack();

            selectFilter(R.string.cinema_selected);
            tapSeat(scenario, cinema.findSeat("H08"));
            tapSeat(scenario, cinema.findSeat("H09"));
            assertSelection(scenario, 0, 0);
            onView(withId(R.id.seat_filter_empty)).check(matches(isDisplayed()));
            onView(withId(R.id.seat_filter_clear)).perform(click());
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Tất cả")));
        }
    }

    @Test
    public void resetAndRotationPreserveFilterAndBottomSheetSelection() {
        Seat seat = CinemaLayout.createDemo().findSeat("H08");
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            selectFilter(R.string.cinema_selected);
            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                map.focusOnSeat(seat);
            });
            onView(withId(R.id.seat_reset_view)).perform(click());
            SystemClock.sleep(400L);
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Đang chọn")));
            assertSelection(scenario, 2, 220_000);

            tapSeat(scenario, seat);
            assertSelection(scenario, 1, 110_000);
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                    Configuration.ORIENTATION_LANDSCAPE);
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Đang chọn")));
            assertSelection(scenario, 1, 110_000);
            onView(withId(R.id.cinema_map)).check(matches(isDisplayed()));
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Đang chọn")));
            assertSelection(scenario, 1, 110_000);
        }
    }

    private static void selectFilter(int label) {
        onView(withId(R.id.seat_filter_button)).perform(click());
        onView(withText(label)).perform(click());
    }

    private static void locateH08() {
        onView(withContentDescription("Định vị ghế H08. VIP · " + format(110_000)))
                .perform(click());
    }

    private static void tapSeat(ActivityScenario<MainActivity> scenario, Seat seat) {
        scenario.onActivity(activity -> {
            CinemaMapView map = activity.findViewById(R.id.cinema_map);
            new CinemaMapGestureTest.TouchInput(map).tap(
                    seat.left + seat.width / 2f, seat.top + CinemaLayout.SEAT_HEIGHT / 2f);
        });
    }

    private static void rotate(ActivityScenario<MainActivity> scenario, int request, int expected) {
        scenario.onActivity(activity -> activity.setRequestedOrientation(request));
        AtomicBoolean rotated = new AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 12_000L;
        while (SystemClock.uptimeMillis() < deadline) {
            scenario.onActivity(activity -> {
                View map = activity.findViewById(R.id.cinema_map);
                rotated.set(activity.getResources().getConfiguration().orientation == expected
                        && map.isLaidOut());
            });
            if (rotated.get()) {
                return;
            }
            SystemClock.sleep(50L);
        }
        fail("Activity did not reach orientation " + expected);
    }
}
