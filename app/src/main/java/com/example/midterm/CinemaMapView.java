package com.example.midterm;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public final class CinemaMapView extends View implements MapGestures.Listener {
    private enum SeatStatus { AVAILABLE, BOOKED, SELECTED }

    static final float MAP_HEIGHT = 405f;
    private static final float LABEL_ZOOM = 2f;
    private static final float FOCUS_ZOOM = 2.5f;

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
    private static final int FOCUSED_BORDER = 0xFFA7F3D0;
    private static final int WHITE = 0xFFFFFFFF;

    private final Paint shapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path screenCurve = new Path();
    private final CinemaLayout cinema = CinemaLayout.createDemo();
    private final MapViewport viewport = new MapViewport(14f, 78f, 340f, 393f);
    private final MapGestures gestures;
    private final String[] rowLabels = new String[CinemaLayout.ROWS.length()];
    private final String heading;
    private final String roomSummary;
    private final String screenLabel;
    private final String standardLabel;
    private final String vipLabel;
    private final String coupleLabel;
    private final String availableLabel;
    private final String bookedLabel;
    private final String selectedLabel;

    private Set<String> selectedSeatIds = Collections.emptySet();
    private SeatFilter filter = SeatFilter.ALL;
    private List<Seat> visibleSeats = cinema.seats;
    private Consumer<Seat> seatTapListener;
    private Seat tappedSeat;
    private Seat focusedSeat;
    private ValueAnimator resetAnimator;
    private float roomWidth = CinemaLayout.ROOM_WIDTH;
    private boolean landscape;
    private float frameScale;
    private float frameX;
    private float frameY;

    public CinemaMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        gestures = new MapGestures(viewport, this, ViewConfiguration.get(context).getScaledTouchSlop());
        for (int row = 0; row < rowLabels.length; row++) {
            rowLabels[row] = String.valueOf(CinemaLayout.ROWS.charAt(row));
        }

        heading = context.getString(R.string.cinema_heading);
        roomSummary = context.getString(R.string.cinema_summary, cinema.seats.size(), rowLabels.length);
        screenLabel = context.getString(R.string.cinema_screen);
        standardLabel = context.getString(R.string.cinema_standard);
        vipLabel = context.getString(R.string.cinema_vip);
        coupleLabel = context.getString(R.string.cinema_couple);
        availableLabel = context.getString(R.string.seat_filter_available);
        bookedLabel = context.getString(R.string.cinema_booked);
        selectedLabel = context.getString(R.string.cinema_selected);
        updateContentDescription();
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);

        shapePaint.setStrokeCap(Paint.Cap.ROUND);
        shapePaint.setStrokeJoin(Paint.Join.ROUND);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        screenCurve.moveTo(56f, 122f);
        screenCurve.quadTo(185f, 99f, 314f, 122f);
    }

    void setDisplayState(Set<String> seatIds, SeatFilter newFilter) {
        if (filter == newFilter && selectedSeatIds.equals(seatIds)) {
            return;
        }
        selectedSeatIds = new HashSet<>(seatIds);
        filter = newFilter;
        updateVisibleSeats();
        if (focusedSeat != null
                && (!seatIds.contains(focusedSeat.id) || !isSeatVisible(focusedSeat))) {
            focusedSeat = null;
        }
        updateContentDescription();
        invalidate();
    }

    private void updateVisibleSeats() {
        if (filter == SeatFilter.ALL) {
            visibleSeats = cinema.seats;
            return;
        }
        visibleSeats = new ArrayList<>();
        for (Seat seat : cinema.seats) {
            if (isSeatVisible(seat)) {
                visibleSeats.add(seat);
            }
        }
    }

    boolean isSeatVisible(Seat seat) {
        return filter.matches(seat, selectedSeatIds);
    }

    boolean hasVisibleSeats() {
        return !visibleSeats.isEmpty();
    }

    void setOnSeatTapListener(Consumer<Seat> listener) {
        seatTapListener = listener;
    }

    List<Seat> seats() {
        return cinema.seats;
    }

    void focusOnSeat(Seat seat) {
        cancelReset();
        gestures.reset();
        focusedSeat = seat;
        viewport.centerOn(seat.left + seat.width / 2f,
                seat.top + CinemaLayout.SEAT_HEIGHT / 2f, FOCUS_ZOOM);
        postInvalidateOnAnimation();
    }

    void resetView() {
        cancelReset();
        gestures.reset();
        focusedSeat = null;
        float startScale = viewport.scale();
        float startX = viewport.offsetX();
        float startY = viewport.offsetY();
        if (startScale == 1f) {
            invalidate();
            return;
        }
        resetAnimator = ValueAnimator.ofFloat(0f, 1f);
        resetAnimator.setDuration(250L);
        resetAnimator.addUpdateListener(animator -> {
            viewport.resetStep(startScale, startX, startY, animator.getAnimatedFraction());
            postInvalidateOnAnimation();
        });
        resetAnimator.start();
    }

    private void cancelReset() {
        if (resetAnimator != null) {
            resetAnimator.cancel();
            resetAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelReset();
        super.onDetachedFromWindow();
    }

    private void updateContentDescription() {
        setContentDescription(getResources().getString(
                R.string.cinema_content_description, cinema.seats.size(), selectedSeatIds.size()));
    }

    static float roomWidthFor(float availableWidth, float availableHeight) {
        return Math.max(CinemaLayout.ROOM_WIDTH, availableWidth * MAP_HEIGHT / availableHeight);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        float margin = 8f * getResources().getDisplayMetrics().density;
        gestures.reset();
        float availableWidth = width - 2f * margin;
        float availableHeight = height - 2f * margin;
        if (availableWidth <= 0f || availableHeight <= 0f) {
            frameScale = 0f;
            return;
        }
        float newWidth = roomWidthFor(availableWidth, availableHeight);
        boolean newLandscape = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        if (newWidth != roomWidth || newLandscape != landscape) {
            cancelReset();
            focusedSeat = null;
            roomWidth = newWidth;
            landscape = newLandscape;
            viewport.setExtraWidth(roomWidth - CinemaLayout.ROOM_WIDTH);
            if (landscape) {
                int lastRow = CinemaLayout.ROWS.length() - 1;
                viewport.showLandscape((CinemaLayout.rowTop(0) + CinemaLayout.rowTop(lastRow)
                        + CinemaLayout.SEAT_HEIGHT) / 2f);
            }
        }
        frameScale = Math.min(availableWidth / roomWidth, availableHeight / MAP_HEIGHT);
        frameX = (width - CinemaLayout.ROOM_WIDTH * frameScale) / 2f;
        frameY = (height - MAP_HEIGHT * frameScale) / 2f;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (frameScale <= 0f || !gestures.handle(event, frameX, frameY, frameScale)) {
            return false;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            cancelReset();
        }
        return true;
    }

    @Override
    public void onViewportChanged() {
        focusedSeat = null;
        postInvalidateOnAnimation();
    }

    @Override
    public void onMapTap(float worldX, float worldY) {
        tappedSeat = cinema.seatAt(worldX, worldY);
        if (tappedSeat != null && !tappedSeat.booked && isSeatVisible(tappedSeat)) {
            performClick();
        }
        tappedSeat = null;
    }

    @Override
    public boolean performClick() {
        boolean handled = super.performClick();
        if (tappedSeat != null && seatTapListener != null) {
            seatTapListener.accept(tappedSeat);
            return true;
        }
        return handled;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (frameScale <= 0f) {
            return;
        }
        canvas.save();
        canvas.translate(frameX, frameY);
        canvas.scale(frameScale, frameScale);
        float panelLeft = (CinemaLayout.ROOM_WIDTH - roomWidth) / 2f;
        drawPanel(canvas, panelLeft);
        drawText(canvas, heading, panelLeft + 21f, 46f, 27f, TEXT, false);
        drawText(canvas, roomSummary, panelLeft + 21f, 67f, 13f, MUTED_TEXT, false);
        drawMap(canvas);
        canvas.restore();
    }

    private void drawPanel(Canvas canvas, float left) {
        float right = left + roomWidth;
        shapePaint.setStyle(Paint.Style.FILL);
        shapePaint.setColor(PANEL);
        canvas.drawRoundRect(left, 0f, right, MAP_HEIGHT, 23f, 23f, shapePaint);
        shapePaint.setColor(DIVIDER);
        shapePaint.setStyle(Paint.Style.STROKE);
        shapePaint.setStrokeWidth(1f);
        canvas.drawRoundRect(left + .5f, .5f, right - .5f, MAP_HEIGHT - .5f, 23f, 23f, shapePaint);
    }

    private void drawMap(Canvas canvas) {
        canvas.save();
        canvas.clipRect(viewport.left, viewport.top, viewport.right, viewport.bottom);
        canvas.translate(viewport.offsetX(), viewport.offsetY());
        canvas.scale(viewport.scale(), viewport.scale());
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
        boolean showIds = viewport.scale() >= LABEL_ZOOM;
        for (int index = 0; index < visibleSeats.size(); index++) {
            Seat seat = visibleSeats.get(index);
            drawSeat(canvas, seat.type, statusOf(seat), seat.left, seat.top,
                    seat.width, CinemaLayout.SEAT_HEIGHT, showIds ? seat.id : null);
        }
        if (focusedSeat != null) {
            shapePaint.setStyle(Paint.Style.STROKE);
            shapePaint.setColor(FOCUSED_BORDER);
            shapePaint.setStrokeWidth(.9f);
            canvas.drawRoundRect(focusedSeat.left - 1.5f, focusedSeat.top - 1.5f,
                    focusedSeat.left + focusedSeat.width + 1.5f,
                    focusedSeat.top + CinemaLayout.SEAT_HEIGHT + 1.5f,
                    4.5f, 4.5f, shapePaint);
        }
        canvas.restore();
    }

    void drawLegendPreview(Canvas canvas, int width, int height) {
        float previewScale = Math.min(width / 300f, height / 60f);
        canvas.save();
        canvas.translate((width - 300f * previewScale) / 2f, (height - 60f * previewScale) / 2f);
        canvas.scale(previewScale, previewScale);
        float left = 15f;
        float top = 13f;
        drawLegendItem(canvas, left, top, Seat.Type.STANDARD, SeatStatus.AVAILABLE, standardLabel);
        drawLegendItem(canvas, left + 108f, top, Seat.Type.VIP, SeatStatus.AVAILABLE, vipLabel);
        drawLegendItem(canvas, left + 178f, top, Seat.Type.COUPLE, SeatStatus.AVAILABLE, coupleLabel);
        drawLegendItem(canvas, left, top + 21f, Seat.Type.STANDARD, SeatStatus.AVAILABLE, availableLabel);
        drawLegendItem(canvas, left + 108f, top + 21f, Seat.Type.STANDARD, SeatStatus.BOOKED, bookedLabel);
        drawLegendItem(canvas, left + 178f, top + 21f, Seat.Type.STANDARD, SeatStatus.SELECTED,
                selectedLabel);
        canvas.restore();
    }

    private void drawLegendItem(Canvas canvas, float left, float top, Seat.Type type,
                                SeatStatus status, String label) {
        float width = type == Seat.Type.COUPLE ? 23f : 15f;
        drawSeat(canvas, type, status, left, top, width, 13f, null);
        drawText(canvas, label, left + width + 6f, top + 10f, 11f, MUTED_TEXT, false);
    }

    private SeatStatus statusOf(Seat seat) {
        if (seat.booked) {
            return SeatStatus.BOOKED;
        }
        return selectedSeatIds.contains(seat.id) ? SeatStatus.SELECTED : SeatStatus.AVAILABLE;
    }

    private void drawSeat(Canvas canvas, Seat.Type type, SeatStatus status, float left, float top,
                          float width, float height, String label) {
        boolean vip = type == Seat.Type.VIP;
        boolean booked = status == SeatStatus.BOOKED;
        boolean selected = status == SeatStatus.SELECTED;
        float right = left + width;
        float bottom = top + height;
        float radius = CinemaLayout.SEAT_CORNER_RADIUS;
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
        float backrestY = top + 2.8f;
        if (type == Seat.Type.COUPLE) {
            drawLine(canvas, left + width * .16f, backrestY, center - 2f, backrestY, 1.1f, backrest);
            drawLine(canvas, center + 2f, backrestY, right - width * .16f, backrestY, 1.1f, backrest);
        } else {
            float halfBackrest = width * .23f;
            drawLine(canvas, center - halfBackrest, backrestY, center + halfBackrest, backrestY,
                    1.1f, backrest);
        }

        if (label != null) {
            drawText(canvas, label, center, top + 11.8f, 5.6f, booked ? MUTED_TEXT : WHITE, true);
            drawStatusMark(canvas, status, right - 3f, top + 3.8f, .48f);
        } else {
            drawStatusMark(canvas, status, center, top + height * .65f, 1f);
        }
    }

    private void drawStatusMark(Canvas canvas, SeatStatus status, float x, float y, float size) {
        if (status == SeatStatus.BOOKED) {
            float radius = 2f * size;
            drawLine(canvas, x - radius, y - radius, x + radius, y + radius, 1.1f * size, MUTED_TEXT);
            drawLine(canvas, x - radius, y + radius, x + radius, y - radius, 1.1f * size, MUTED_TEXT);
        } else if (status == SeatStatus.SELECTED) {
            drawLine(canvas, x - 2.5f * size, y, x - .5f * size, y + 2f * size, 1.2f * size, WHITE);
            drawLine(canvas, x - .5f * size, y + 2f * size, x + 3f * size, y - 2.5f * size,
                    1.2f * size, WHITE);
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
