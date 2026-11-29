package com.example.midterm;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.example.midterm.SeatMapToolsTest.rotate;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CinemaMapGestureTest {
    @Test
    public void selectsCorrectSeatsAfterPinchAndDragAndIgnoresBookedSeats() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            scenario.onActivity(activity -> {
                CinemaMapView view = activity.findViewById(R.id.cinema_map);
                List<String> taps = new ArrayList<>();
                view.setOnSeatTapListener(seat -> taps.add(seat.id));
                TouchInput input = new TouchInput(view);

                input.down(125f, 230f);
                input.send(MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                        125f, 230f, 185f, 230f);
                input.send(MotionEvent.ACTION_MOVE, 95f, 230f, 215f, 230f);
                input.send(MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                        95f, 230f, 215f, 230f);
                input.send(MotionEvent.ACTION_UP, 95f, 230f);
                input.drag(155f, 230f, 180f, 245f);
                assertTrue(taps.isEmpty());

                Seat single = displayedSeat(view, "E06");
                input.tap(2f * (single.left + single.width - .25f) - 130f,
                        2f * (single.top + 7.5f) - 215f);

                input.drag(170f, 360f, 170f, 150f);
                Seat couple = displayedSeat(view, "K04");
                float coupleScreenY = 2f * (couple.top + 7.5f) - 393f;
                input.tap(2f * (couple.left + couple.width - 1f) - 130f, coupleScreenY);
                float aisle = (couple.left + couple.width + displayedSeat(view, "K05").left) / 2f;
                input.tap(2f * aisle - 130f, coupleScreenY);
                Seat booked = displayedSeat(view, "K02");
                input.tap(2f * (booked.left + 7f) - 130f, coupleScreenY);

                assertEquals(Arrays.asList("E06", "K04"), taps);
            });
        }
    }

    @Test
    public void togglesSelectionAndRetainsItOnActivityRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            rotate(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    Configuration.ORIENTATION_PORTRAIT);
            scenario.onActivity(activity -> {
                CinemaMapView view = activity.findViewById(R.id.cinema_map);
                Seat seat = displayedSeat(view, "A07");
                new TouchInput(view).tap(seat.left + 7f, seat.top + 7f);
                assertEquals(activity.getString(R.string.cinema_content_description, 154, 3),
                        view.getContentDescription().toString());
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                CinemaMapView view = activity.findViewById(R.id.cinema_map);
                Seat seat = displayedSeat(view, "A07");
                assertEquals(activity.getString(R.string.cinema_content_description, 154, 3),
                        view.getContentDescription().toString());
                new TouchInput(view).tap(seat.left + 7f, seat.top + 7f);
                assertEquals(activity.getString(R.string.cinema_content_description, 154, 2),
                        view.getContentDescription().toString());
            });
        }
    }

    static Seat displayedSeat(CinemaMapView map, String id) {
        return map.seats().stream().filter(seat -> seat.id.equals(id)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing seat " + id));
    }

    static final class TouchInput {
        final float roomWidth;
        private final CinemaMapView view;
        private final float scale;
        private final float offsetX;
        private final float offsetY;
        private long downTime;

        TouchInput(CinemaMapView view) {
            this.view = view;
            float height = CinemaMapView.MAP_HEIGHT;
            float margin = 8f * view.getResources().getDisplayMetrics().density;
            float availableWidth = view.getWidth() - 2f * margin;
            float availableHeight = view.getHeight() - 2f * margin;
            roomWidth = CinemaMapView.roomWidthFor(availableWidth, availableHeight);
            scale = Math.min(availableWidth / roomWidth, availableHeight / height);
            assertTrue("The seat map must be laid out before sending touches", scale > 0f);
            offsetX = (view.getWidth() - CinemaLayout.ROOM_WIDTH * scale) / 2f;
            offsetY = (view.getHeight() - height * scale) / 2f;
        }

        void tap(float x, float y) {
            down(x, y);
            send(MotionEvent.ACTION_UP, x, y);
        }

        void drag(float fromX, float fromY, float toX, float toY) {
            down(fromX, fromY);
            send(MotionEvent.ACTION_MOVE, toX, toY);
            send(MotionEvent.ACTION_UP, toX, toY);
        }

        void down(float x, float y) {
            downTime = SystemClock.uptimeMillis();
            send(MotionEvent.ACTION_DOWN, x, y);
        }

        void send(int action, float... positions) {
            int count = positions.length / 2;
            MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[count];
            MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
            for (int i = 0; i < count; i++) {
                properties[i] = new MotionEvent.PointerProperties();
                properties[i].id = i;
                properties[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
                coords[i] = new MotionEvent.PointerCoords();
                coords[i].x = offsetX + positions[2 * i] * scale;
                coords[i].y = offsetY + positions[2 * i + 1] * scale;
                coords[i].pressure = 1f;
                coords[i].size = 1f;
            }
            MotionEvent event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action,
                    count, properties, coords, 0, 0, 1f, 1f, 0, 0,
                    InputDevice.SOURCE_TOUCHSCREEN, 0);
            try {
                assertTrue(view.dispatchTouchEvent(event));
            } finally {
                event.recycle();
            }
        }
    }
}
