package com.example.midterm;

import org.junit.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class CinemaLayoutTest {
    @Test
    public void all154SeatsHaveUniqueIdsAndStayClearOfTheAisle() {
        CinemaLayout cinema = CinemaLayout.createDemo();
        Set<String> ids = new HashSet<>();
        Map<Seat.Type, Integer> counts = new EnumMap<>(Seat.Type.class);
        float aisleStart = CinemaLayout.SEAT_LEFT
                + CinemaLayout.UNITS_BEFORE_AISLE * CinemaLayout.SEAT_PITCH;
        float aisleEnd = aisleStart + CinemaLayout.AISLE_WIDTH;

        for (Seat seat : cinema.seats) {
            assertTrue("Duplicate ID " + seat.id, ids.add(seat.id));
            assertTrue("Seat crosses aisle " + seat.id,
                    seat.left + seat.width <= aisleStart || seat.left >= aisleEnd);
            counts.merge(seat.type, 1, Integer::sum);
        }

        assertEquals(154, ids.size());
        assertEquals(Integer.valueOf(98), counts.get(Seat.Type.STANDARD));
        assertEquals(Integer.valueOf(42), counts.get(Seat.Type.VIP));
        assertEquals(Integer.valueOf(14), counts.get(Seat.Type.COUPLE));
        assertTrue(cinema.findSeat("H05").booked);
        assertFalse(cinema.findSeat("H08").booked);
        assertFalse(cinema.findSeat("H09").booked);
    }

    @Test
    public void hitTestMatchesSeatEdgesAndKeepsGapsEmpty() {
        CinemaLayout cinema = CinemaLayout.createDemo();
        Seat single = cinema.findSeat("A08");
        float rowCenter = single.top + CinemaLayout.SEAT_HEIGHT / 2f;
        assertSame(single, cinema.seatAt(single.left + single.width, rowCenter));
        assertNull(cinema.seatAt(single.left + single.width + .1f, rowCenter));
        assertNull(cinema.seatAt(single.left, single.top));
        assertNull(cinema.seatAt(single.left + single.width + 12f, rowCenter));

        Seat couple = cinema.findSeat("K04");
        float coupleCenter = couple.top + CinemaLayout.SEAT_HEIGHT / 2f;
        assertSame(couple, cinema.seatAt(couple.left + 1f, coupleCenter));
        assertSame(couple, cinema.seatAt(couple.left + couple.width - 1f, coupleCenter));
        assertSame(cinema.findSeat("H05"),
                cinema.seatAt(cinema.findSeat("H05").left + 7f, CinemaLayout.rowTop(7) + 7f));
    }
}
