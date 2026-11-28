package com.example.midterm;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

final class SelectedSeatsSheet {
    private final BottomSheetBehavior<View> behavior;
    private final View header;
    private final View body;
    private final View empty;
    private final RecyclerView list;
    private final TextView count;
    private final TextView total;
    private final TextView toggle;
    private final SeatAdapter adapter;
    private final NumberFormat priceFormat = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("vi-VN"));

    SelectedSeatsSheet(View coordinator, View sheet, Predicate<Seat> onLocate, Consumer<Seat> onRemove) {
        behavior = BottomSheetBehavior.from(sheet);
        behavior.setGestureInsetBottomIgnored(true);
        header = sheet.findViewById(R.id.seat_sheet_header);
        body = sheet.findViewById(R.id.seat_sheet_body);
        empty = sheet.findViewById(R.id.seat_sheet_empty);
        list = sheet.findViewById(R.id.selected_seat_list);
        count = sheet.findViewById(R.id.seat_sheet_count);
        total = sheet.findViewById(R.id.seat_sheet_total);
        toggle = sheet.findViewById(R.id.seat_sheet_toggle);

        adapter = new SeatAdapter(seat -> {
            if (onLocate.test(seat)) {
                behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }
        }, onRemove);
        list.setLayoutManager(new LinearLayoutManager(sheet.getContext()));
        list.setAdapter(adapter);

        header.setOnClickListener(view -> behavior.setState(isExpanded()
                ? BottomSheetBehavior.STATE_COLLAPSED : BottomSheetBehavior.STATE_EXPANDED));
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED
                        || newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    updateHeader();
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
            }
        });
        sheet.post(this::updateHeader);

        int peekHeight = sheet.getResources().getDimensionPixelSize(R.dimen.seat_sheet_peek);
        int maxHeight = sheet.getResources().getDimensionPixelSize(R.dimen.seat_sheet_max_height);
        coordinator.addOnLayoutChangeListener((view, left, top, right, bottom,
                                               oldLeft, oldTop, oldRight, oldBottom) -> {
            int height = bottom - top;
            int expandedHeight = Math.min(height,
                    Math.max(peekHeight, Math.min(maxHeight, height / 2)));
            ViewGroup.LayoutParams params = sheet.getLayoutParams();
            if (expandedHeight > 0 && params.height != expandedHeight) {
                params.height = expandedHeight;
                sheet.setLayoutParams(params);
            }
        });
    }

    void showSelection(List<Seat> selection) {
        int totalPrice = 0;
        for (Seat seat : selection) {
            totalPrice += seat.type.priceVnd;
        }
        adapter.submitList(selection);
        list.setVisibility(selection.isEmpty() ? View.GONE : View.VISIBLE);
        empty.setVisibility(selection.isEmpty() ? View.VISIBLE : View.GONE);
        count.setText(count.getResources().getString(R.string.seat_sheet_count, selection.size()));
        total.setText(total.getResources().getString(R.string.seat_sheet_total,
                priceFormat.format(totalPrice)));
        updateHeader();
    }

    private boolean isExpanded() {
        return behavior.getState() == BottomSheetBehavior.STATE_EXPANDED;
    }

    private void updateHeader() {
        boolean expanded = isExpanded();
        toggle.setText(expanded ? R.string.seat_sheet_collapse : R.string.seat_sheet_expand);
        header.setContentDescription(header.getResources().getString(
                R.string.seat_sheet_summary_accessibility,
                count.getText(), total.getText(), toggle.getText()));
        body.setImportantForAccessibility(expanded ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    private final class SeatAdapter extends ListAdapter<Seat, SeatRow> {
        private final Consumer<Seat> onLocate;
        private final Consumer<Seat> onRemove;

        SeatAdapter(Consumer<Seat> onLocate, Consumer<Seat> onRemove) {
            super(new DiffUtil.ItemCallback<Seat>() {
                @Override
                public boolean areItemsTheSame(@NonNull Seat oldSeat, @NonNull Seat newSeat) {
                    return oldSeat.id.equals(newSeat.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull Seat oldSeat, @NonNull Seat newSeat) {
                    return oldSeat.type == newSeat.type;
                }
            });
            this.onLocate = onLocate;
            this.onRemove = onRemove;
        }

        @NonNull
        @Override
        public SeatRow onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View row = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.selected_seat_row, parent, false);
            return new SeatRow(row);
        }

        @Override
        public void onBindViewHolder(@NonNull SeatRow holder, int position) {
            Seat seat = getItem(position);
            Resources resources = holder.itemView.getResources();
            int typeLabel;
            switch (seat.type) {
                case VIP: typeLabel = R.string.cinema_vip; break;
                case COUPLE: typeLabel = R.string.cinema_couple; break;
                default: typeLabel = R.string.cinema_standard;
            }
            String details = resources.getString(
                    R.string.seat_sheet_row_details, resources.getString(typeLabel),
                    priceFormat.format(seat.type.priceVnd));
            holder.id.setText(seat.id);
            holder.detail.setText(details);
            holder.locate.setContentDescription(resources.getString(
                    R.string.seat_sheet_locate_accessibility, seat.id, details));
            holder.remove.setContentDescription(resources.getString(
                    R.string.seat_sheet_remove_accessibility, seat.id));
            holder.locate.setOnClickListener(view -> onLocate.accept(seat));
            holder.remove.setOnClickListener(view -> onRemove.accept(seat));
        }
    }

    private static final class SeatRow extends RecyclerView.ViewHolder {
        final View locate;
        final View remove;
        final TextView id;
        final TextView detail;

        SeatRow(View row) {
            super(row);
            locate = row.findViewById(R.id.selected_seat_locate);
            remove = row.findViewById(R.id.selected_seat_remove);
            id = row.findViewById(R.id.selected_seat_id);
            detail = row.findViewById(R.id.selected_seat_detail);
        }
    }
}
