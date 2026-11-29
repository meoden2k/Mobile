package com.example.midterm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class CinemaLayout {
    static final float ROOM_WIDTH = 360f;
    static final String ROWS = "ABCDEFGHIJKL";
    static final int UNITS_PER_ROW = 14;
    static final int UNITS_BEFORE_AISLE = 8;
    static final float SEAT_LEFT = 44f;
    static final float SEAT_PITCH = 19f;
    static final float SEAT_GAP = 4f;
    static final float SEAT_HEIGHT = 15f;
    static final float SEAT_CORNER_RADIUS = 3.5f;
    static final float AISLE_WIDTH = 20f;

    final List<Seat> seats;

    private CinemaLayout(List<Seat> seats) {
        this.seats = Collections.unmodifiableList(seats);
    }

    static CinemaLayout createDemo() {
        Set<String> bookings = new HashSet<>(Arrays.asList(
                "A03", "B12", "C07", "D04", "D10", "E02", "E13", "F06", "G08",
                "H05", "H11", "I03", "I12", "J06", "K02", "L06"
        ));
        List<Seat> seats = new ArrayList<>(154);
        for (int row = 0; row < ROWS.length(); row++) {
            Seat.Type type = typeForRow(row);
            int unitsPerSeat = type == Seat.Type.COUPLE ? 2 : 1;
            int seatCount = UNITS_PER_ROW / unitsPerSeat;
            for (int seatNumber = 1; seatNumber <= seatCount; seatNumber++) {
                String id = ROWS.charAt(row) + (seatNumber < 10 ? "0" : "") + seatNumber;
                int unit = (seatNumber - 1) * unitsPerSeat;
                float left = SEAT_LEFT + unit * SEAT_PITCH;
                if (unit >= UNITS_BEFORE_AISLE) {
                    left += AISLE_WIDTH;
                }
                float width = unitsPerSeat * SEAT_PITCH - SEAT_GAP;
                seats.add(new Seat(id, type, bookings.contains(id), left, rowTop(row), width));
            }
        }
        return new CinemaLayout(seats);
    }

    static float rowTop(int row) {
        float top = 143f + row * 19f;
        if (row >= 7) {
            top += 8f;
        }
        if (row >= 10) {
            top += 8f;
        }
        return top;
    }

    private static Seat.Type typeForRow(int row) {
        if (row >= 10) {
            return Seat.Type.COUPLE;
        }
        return row >= 7 ? Seat.Type.VIP : Seat.Type.STANDARD;
    }

    Seat findSeat(String id) {
        for (Seat seat : seats) {
            if (seat.id.equals(id)) {
                return seat;
            }
        }
        throw new IllegalArgumentException("Unknown seat " + id);
    }

    Seat seatAt(float x, float y) {
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            if (seat.contains(x, y)) {
                return seat;
            }
        }
        return null;
    }
}
