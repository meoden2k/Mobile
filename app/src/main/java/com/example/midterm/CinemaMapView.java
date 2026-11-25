package com.example.midterm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CinemaMapView extends View {
    private enum SeatStatus { AVAILABLE, BOOKED, SELECTED }

    private static final float PORTRAIT_WIDTH = 360f;
    private static final float PORTRAIT_HEIGHT = 568f;
    private static final float LANDSCAPE_WIDTH = 680f;
    private static final float LANDSCAPE_HEIGHT = 415f;

    private static final int PANEL = 0xFF101722;
    private static final int TEXT = 0xFFF3F7FB;
    private static final int MUTED_TEXT = 0xFFB8C2CF;
    private static final int DIVIDER = 0xFF344356;
    private static final int SCREEN = 0xFF93C5FD;
    private static final int SCREEN_GLOW = 0x2293C5FD;
    private static final int AVAILABLE = 0xFF52647B;
    private static final int BOOKED = 0xFF293544;
    private static final int VIP = 0xFFEABF68;
    private static final int BOOKED_VIP = 0xFF9D783F;
    private static final int SELECTED = 0xFF0F766E;
    private static final int SELECTED_BORDER = 0xFF5EEAD4;
    private static final int WHITE = 0xFFFFFFFF;

    private final Paint shapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path screenCurve = new Path();
    private final List<Seat> seats;
    private final Seat[] detailSeats;
    private final String[] rowLabels = new String[CinemaLayout.ROWS.length()];
    private final String heading;
    private final String roomSummary;
    private final String screenLabel;
    private final String legendHeading;
    private final String detailsHeading;
    private final String standardLabel;
    private final String vipLabel;
    private final String coupleLabel;
    private final String availableLabel;
    private final String bookedLabel;
    private final String selectedLabel;

    private Set<String> selectedSeatIds = Collections.emptySet();
    private boolean landscape;
    private float worldWidth;
    private float worldHeight;
    private float scale;
    private float offsetX;
    private float offsetY;

    public CinemaMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        CinemaLayout cinema = CinemaLayout.createDemo();
        seats = cinema.seats;
        detailSeats = new Seat[]{
                cinema.findSeat("A07"), cinema.findSeat("H05"), cinema.findSeat("H08")
        };
        for (int row = 0; row < rowLabels.length; row++) {
            rowLabels[row] = String.valueOf(CinemaLayout.ROWS.charAt(row));
        }

        heading = context.getString(R.string.cinema_heading);
        roomSummary = context.getString(R.string.cinema_summary, seats.size(), rowLabels.length);
        screenLabel = context.getString(R.string.cinema_screen);
        legendHeading = context.getString(R.string.cinema_legend);
        detailsHeading = context.getString(R.string.cinema_details);
        standardLabel = context.getString(R.string.cinema_standard);
        vipLabel = context.getString(R.string.cinema_vip);
        coupleLabel = context.getString(R.string.cinema_couple);
        availableLabel = context.getString(R.string.cinema_available);
        bookedLabel = context.getString(R.string.cinema_booked);
        selectedLabel = context.getString(R.string.cinema_selected);
        setContentDescription(context.getString(R.string.cinema_content_description, seats.size()));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);

        shapePaint.setStrokeCap(Paint.Cap.ROUND);
        shapePaint.setStrokeJoin(Paint.Join.ROUND);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        screenCurve.moveTo(56f, 122f);
        screenCurve.quadTo(185f, 99f, 314f, 122f);
    }

    void setSelectedSeatIds(Set<String> seatIds) {
        if (!selectedSeatIds.equals(seatIds)) {
            selectedSeatIds = new HashSet<>(seatIds);
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        landscape = width > height * 1.15f;
        worldWidth = landscape ? LANDSCAPE_WIDTH : PORTRAIT_WIDTH;
        worldHeight = landscape ? LANDSCAPE_HEIGHT : PORTRAIT_HEIGHT;
        float margin = 8f * getResources().getDisplayMetrics().density;
        scale = Math.min((width - 2f * margin) / worldWidth, (height - 2f * margin) / worldHeight);
        offsetX = (width - worldWidth * scale) / 2f;
        offsetY = (height - worldHeight * scale) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (scale <= 0f) {
            return;
        }
        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);
        drawPanel(canvas);
        drawMap(canvas);
        if (landscape) {
            drawLine(canvas, 351f, 26f, 351f, 389f, 1f, DIVIDER);
            drawText(canvas, legendHeading, 373f, 53f, 16f, TEXT, false);
            drawLegend(canvas, 373f, 70f);
            drawDetails(canvas, 373f, 151f);
        } else {
            drawLegend(canvas, 21f, 404f);
            drawDetails(canvas, 21f, 454f);
        }
        canvas.restore();
    }

    private void drawPanel(Canvas canvas) {
        shapePaint.setStyle(Paint.Style.FILL);
        shapePaint.setColor(PANEL);
        canvas.drawRoundRect(0f, 0f, worldWidth, worldHeight, 23f, 23f, shapePaint);
        shapePaint.setColor(DIVIDER);
        shapePaint.setStyle(Paint.Style.STROKE);
        shapePaint.setStrokeWidth(1f);
        canvas.drawRoundRect(.5f, .5f, worldWidth - .5f, worldHeight - .5f, 23f, 23f, shapePaint);
    }

    private void drawMap(Canvas canvas) {
        drawText(canvas, heading, 21f, 46f, 27f, TEXT, false);
        drawText(canvas, roomSummary, 21f, 67f, 13f, MUTED_TEXT, false);
        drawText(canvas, screenLabel, 185f, 99f, 11f, SCREEN, true);
        shapePaint.setStyle(Paint.Style.STROKE);
        shapePaint.setStrokeWidth(9f);
        shapePaint.setColor(SCREEN_GLOW);
        canvas.drawPath(screenCurve, shapePaint);
        shapePaint.setStrokeWidth(2.5f);
        shapePaint.setColor(SCREEN);
        canvas.drawPath(screenCurve, shapePaint);

        for (int row = 0; row < rowLabels.length; row++) {
            drawText(canvas, rowLabels[row], 24f, CinemaLayout.rowTop(row) + 11f,
                    10f, MUTED_TEXT, false);
        }
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            drawSeat(canvas, seat.type, statusOf(seat), seat.left, seat.top,
                    seat.width, CinemaLayout.SEAT_HEIGHT, null);
        }
    }

    private void drawLegend(Canvas canvas, float left, float top) {
        drawLegendItem(canvas, left, top, Seat.Type.STANDARD, SeatStatus.AVAILABLE, standardLabel);
        drawLegendItem(canvas, left + 108f, top, Seat.Type.VIP, SeatStatus.AVAILABLE, vipLabel);
        drawLegendItem(canvas, left + 178f, top, Seat.Type.COUPLE, SeatStatus.AVAILABLE, coupleLabel);
        drawLegendItem(canvas, left, top + 20f, Seat.Type.STANDARD, SeatStatus.BOOKED, bookedLabel);
        drawLegendItem(canvas, left + 108f, top + 20f, Seat.Type.STANDARD, SeatStatus.SELECTED,
                selectedLabel);
    }

    private void drawLegendItem(Canvas canvas, float left, float top, Seat.Type type,
                                SeatStatus status, String label) {
        float width = type == Seat.Type.COUPLE ? 23f : 15f;
        drawSeat(canvas, type, status, left, top, width, 13f, null);
        drawText(canvas, label, left + width + 6f, top + 10f, 11f, MUTED_TEXT, false);
    }

    private void drawDetails(Canvas canvas, float left, float top) {
        drawLine(canvas, left, top, left + 296f, top, 1f, DIVIDER);
        drawText(canvas, detailsHeading, left, top + 23f, 13f, TEXT, false);
        for (int index = 0; index < detailSeats.length; index++) {
            Seat seat = detailSeats[index];
            SeatStatus status = statusOf(seat);
            float sampleLeft = left + 16f + 98f * index;
            drawSeat(canvas, seat.type, status, sampleLeft, top + 35f, 58f, 37f, seat.id);
            drawText(canvas, statusLabel(status), sampleLeft + 29f, top + 91f, 11f,
                    MUTED_TEXT, true);
        }
    }

    private SeatStatus statusOf(Seat seat) {
        if (seat.booked) {
            return SeatStatus.BOOKED;
        }
        return selectedSeatIds.contains(seat.id) ? SeatStatus.SELECTED : SeatStatus.AVAILABLE;
    }

    private String statusLabel(SeatStatus status) {
        switch (status) {
            case BOOKED: return bookedLabel;
            case SELECTED: return selectedLabel;
            default: return availableLabel;
        }
    }

    private void drawSeat(Canvas canvas, Seat.Type type, SeatStatus status, float left, float top,
                          float width, float height, String label) {
        boolean vip = type == Seat.Type.VIP;
        boolean booked = status == SeatStatus.BOOKED;
        boolean selected = status == SeatStatus.SELECTED;
        float right = left + width;
        float bottom = top + height;
        float radius = height > 20f ? 7f : 3.5f;
        float center = left + width / 2f;
        int vipDetail = booked ? BOOKED_VIP : VIP;
        shapePaint.setStyle(Paint.Style.FILL);
        shapePaint.setColor(selected ? SELECTED : booked ? BOOKED : AVAILABLE);
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, shapePaint);
        if (vip || selected) {
            shapePaint.setColor(selected ? SELECTED_BORDER : vipDetail);
            shapePaint.setStyle(Paint.Style.STROKE);
            shapePaint.setStrokeWidth(selected ? 1.3f : 1f);
            canvas.drawRoundRect(left + .5f, top + .5f, right - .5f, bottom - .5f,
                    radius, radius, shapePaint);
        }

        int backrest = vip ? vipDetail : booked ? DIVIDER : 0xFF9AAAC0;
        float backrestY = top + (label == null ? 2.8f : 5.5f);
        if (type == Seat.Type.COUPLE) {
            drawLine(canvas, left + width * .16f, backrestY, center - 2f, backrestY, 1.1f, backrest);
            drawLine(canvas, center + 2f, backrestY, right - width * .16f, backrestY, 1.1f, backrest);
        } else {
            float halfBackrest = width * .23f;
            drawLine(canvas, center - halfBackrest, backrestY, center + halfBackrest, backrestY,
                    label == null ? 1.1f : 1.6f, backrest);
        }

        if (label != null) {
            drawText(canvas, label, center, top + 24f, 13f, booked ? MUTED_TEXT : WHITE, true);
        }
        float iconX = label == null ? center : right - 7f;
        float iconY = label == null ? top + height * .65f : bottom - 7f;
        if (booked) {
            drawLine(canvas, iconX - 2f, iconY - 2f, iconX + 2f, iconY + 2f, 1.1f, MUTED_TEXT);
            drawLine(canvas, iconX - 2f, iconY + 2f, iconX + 2f, iconY - 2f, 1.1f, MUTED_TEXT);
        } else if (selected) {
            drawLine(canvas, iconX - 2.5f, iconY, iconX - .5f, iconY + 2f, 1.2f, WHITE);
            drawLine(canvas, iconX - .5f, iconY + 2f, iconX + 3f, iconY - 2.5f, 1.2f, WHITE);
        }
    }

    private void drawLine(Canvas canvas, float x1, float y1, float x2, float y2,
                          float width, int color) {
        shapePaint.setColor(color);
        shapePaint.setStyle(Paint.Style.STROKE);
        shapePaint.setStrokeWidth(width);
        canvas.drawLine(x1, y1, x2, y2, shapePaint);
    }

    private void drawText(Canvas canvas, String text, float x, float baseline, float size,
                          int color, boolean centered) {
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        textPaint.setTextAlign(centered ? Paint.Align.CENTER : Paint.Align.LEFT);
        canvas.drawText(text, x, baseline, textPaint);
    }
}
