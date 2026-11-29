package com.example.midterm;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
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
import static com.example.midterm.CinemaMapGestureTest.displayedSeat;
import static com.example.midterm.SelectedSeatsSheetTest.assertSelection;
import static com.example.midterm.SelectedSeatsSheetTest.format;
import static com.example.midterm.SelectedSeatsSheetTest.openSheet;
import static com.example.midterm.SelectedSeatsSheetTest.waitForSheetState;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

@RunWith(AndroidJUnit4.class)
public class SeatMapToolsTest {
    @Test
    public void hiddenSeatStaysSelectedAndCanBeLocatedAfterClearingFilter() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            selectFilter(R.string.seat_filter_available);
            tapSeat(scenario, "H08");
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
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            onView(withId(R.id.seat_legend_button)).perform(click());
            onView(withContentDescription(R.string.cinema_legend_description))
                    .check(matches(isDisplayed()));
            pressBack();

            selectFilter(R.string.cinema_selected);
            tapSeat(scenario, "H08");
            tapSeat(scenario, "H09");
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
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            selectFilter(R.string.cinema_selected);
            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                map.focusOnSeat(seat);
            });
            onView(withId(R.id.seat_reset_view)).perform(click());
            SystemClock.sleep(400L);
            onView(withId(R.id.seat_filter_button)).check(matches(withText("Lọc · Đang chọn")));
            assertSelection(scenario, 2, 220_000);

            tapSeat(scenario, seat.id);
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

    @Test
    public void landscapeZoomKeepsSeatPositionsAndLocatesTheSameFarRightSeat() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            tapSeat(scenario, "A14");
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                    Configuration.ORIENTATION_LANDSCAPE);
            assertSelection(scenario, 3, 300_000);

            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                CinemaMapGestureTest.TouchInput input = new CinemaMapGestureTest.TouchInput(map);
                Seat seat = displayedSeat(map, "H08");
                Seat original = CinemaLayout.createDemo().findSeat("H08");
                assertEquals(original.left, seat.left, .01f);
                assertEquals(original.width, seat.width, .01f);
                MapViewport expected = landscapeViewport(input);
                assertTrue(expected.scale() > 1f);
                input.tap((seat.left + seat.width / 2f) * expected.scale() + expected.offsetX(),
                        (seat.top + CinemaLayout.SEAT_HEIGHT / 2f) * expected.scale()
                                + expected.offsetY());
            });
            assertSelection(scenario, 2, 190_000);

            scenario.onActivity(activity ->
                    assertTrue(activity.findViewById(R.id.seat_sheet_header).performClick()));
            waitForSheetState(scenario, BottomSheetBehavior.STATE_EXPANDED);
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.selected_seat_list);
                RecyclerView.ViewHolder row = list.findViewHolderForAdapterPosition(0);
                assertNotNull(row);
                TextView code = row.itemView.findViewById(R.id.selected_seat_id);
                assertEquals("A14", code.getText().toString());
                assertTrue(row.itemView.findViewById(R.id.selected_seat_locate).performClick());
            });
            waitForSheetState(scenario, BottomSheetBehavior.STATE_COLLAPSED);
            scenario.onActivity(activity -> {
                CinemaMapView map = activity.findViewById(R.id.cinema_map);
                CinemaMapGestureTest.TouchInput input = new CinemaMapGestureTest.TouchInput(map);
                Seat rightSeat = displayedSeat(map, "A14");
                float x = rightSeat.left + rightSeat.width / 2f;
                float y = rightSeat.top + CinemaLayout.SEAT_HEIGHT / 2f;
                MapViewport expected = landscapeViewport(input);
                expected.centerOn(x, y, 2.5f);
                input.tap(x * expected.scale() + expected.offsetX(),
                        y * expected.scale() + expected.offsetY());
            });
            assertSelection(scenario, 1, 110_000);
        }
    }

    private static MapViewport landscapeViewport(CinemaMapGestureTest.TouchInput input) {
        MapViewport expected = new MapViewport(14f, 78f, 340f, 393f);
        expected.setExtraWidth(input.roomWidth - CinemaLayout.ROOM_WIDTH);
        expected.showLandscape(263f);
        return expected;
    }

    private static void selectFilter(int label) {
        onView(withId(R.id.seat_filter_button)).perform(click());
        onView(withText(label)).perform(click());
    }

    private static void locateH08() {
        onView(withContentDescription("Định vị ghế H08. VIP · " + format(110_000)))
                .perform(click());
    }

    private static void tapSeat(ActivityScenario<MainActivity> scenario, String id) {
        scenario.onActivity(activity -> {
            CinemaMapView map = activity.findViewById(R.id.cinema_map);
            Seat seat = displayedSeat(map, id);
            new CinemaMapGestureTest.TouchInput(map).tap(
                    seat.left + seat.width / 2f, seat.top + CinemaLayout.SEAT_HEIGHT / 2f);
        });
    }

    static void rotate(ActivityScenario<MainActivity> scenario, int request, int expected) {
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
