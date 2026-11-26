package com.example.midterm;

final class Seat {
    enum Type {
        STANDARD(80_000), VIP(110_000), COUPLE(160_000);

        final int priceVnd;

        Type(int priceVnd) {
            this.priceVnd = priceVnd;
        }
    }

    final String id;
    final Type type;
    final boolean booked;
    final float left;
    final float top;
    final float width;

    Seat(String id, Type type, boolean booked, float left, float top, float width) {
        this.id = id;
        this.type = type;
        this.booked = booked;
        this.left = left;
        this.top = top;
        this.width = width;
    }

    boolean contains(float x, float y) {
        float right = left + width;
        float bottom = top + CinemaLayout.SEAT_HEIGHT;
        if (x < left || x > right || y < top || y > bottom) {
            return false;
        }
        float radius = CinemaLayout.SEAT_CORNER_RADIUS;
        float dx = x - Math.max(left + radius, Math.min(x, right - radius));
        float dy = y - Math.max(top + radius, Math.min(y, bottom - radius));
        return dx * dx + dy * dy <= radius * radius;
    }
}
