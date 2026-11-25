package com.example.midterm;

final class Seat {
    enum Type { STANDARD, VIP, COUPLE }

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
}
