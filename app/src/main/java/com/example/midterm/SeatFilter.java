package com.example.midterm;

import java.util.Set;

enum SeatFilter {
    ALL(R.string.seat_filter_all),
    AVAILABLE(R.string.seat_filter_available),
    BOOKED(R.string.cinema_booked),
    SELECTED(R.string.cinema_selected);

    final int label;

    SeatFilter(int label) {
        this.label = label;
    }

    boolean matches(Seat seat, Set<String> selectedSeatIds) {
        switch (this) {
            case AVAILABLE: return !seat.booked && !selectedSeatIds.contains(seat.id);
            case BOOKED: return seat.booked;
            case SELECTED: return !seat.booked && selectedSeatIds.contains(seat.id);
            default: return true;
        }
    }
}
