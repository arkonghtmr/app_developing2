package ru.mirea.fedorov.cinesense.presentation;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;

public class ShowAdapter extends RecyclerView.Adapter<ShowAdapter.ShowViewHolder> {
    private static final int VIEW_TYPE_LIST = 0;
    private static final int VIEW_TYPE_GRID = 1;

    public interface OnShowClickListener {
        void onShowClick(Show show);
    }

    private final OnShowClickListener listener;
    private List<ShowItemState> items = new ArrayList<>();
    private boolean gridMode;

    public ShowAdapter(OnShowClickListener listener) {
        this.listener = listener;
    }

    public void setGridMode(boolean gridMode) {
        if (this.gridMode != gridMode) {
            this.gridMode = gridMode;
            notifyDataSetChanged();
        }
    }

    public void setItems(List<ShowItemState> newItems) {
        this.items = newItems == null ? new ArrayList<>() : new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return gridMode ? VIEW_TYPE_GRID : VIEW_TYPE_LIST;
    }

    @NonNull
    @Override
    public ShowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutRes = viewType == VIEW_TYPE_GRID ? R.layout.item_show_grid : R.layout.item_show;
        View view = LayoutInflater.from(parent.getContext())
                .inflate(layoutRes, parent, false);
        return new ShowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShowViewHolder holder, int position) {
        ShowItemState state = items.get(position);
        holder.bind(state, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ShowViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageViewPoster;
        private final TextView textViewTitle;
        private final TextView textViewMeta;
        private final TextView textViewGenres;
        private final TextView textViewRating;
        private final TextView textViewWatchStatus;

        ShowViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewPoster = itemView.findViewById(R.id.imageViewPoster);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewMeta = itemView.findViewById(R.id.textViewMeta);
            textViewGenres = itemView.findViewById(R.id.textViewGenres);
            textViewRating = itemView.findViewById(R.id.textViewRating);
            textViewWatchStatus = itemView.findViewById(R.id.textViewWatchStatus);
        }

        void bind(ShowItemState state, OnShowClickListener listener) {
            Show show = state.getShow();
            textViewTitle.setText(show.getTitle());

            String meta = show.getPremieredYear();
            if (!show.getNetworkName().isEmpty()) {
                meta = meta.isEmpty() ? show.getNetworkName() : meta + " · " + show.getNetworkName();
            }
            textViewMeta.setText(meta);
            textViewGenres.setText(TextUtils.join(" · ", show.getGenres()));

            if (show.getRating() > 0) {
                textViewRating.setText(String.format(Locale.US, "★ %.1f", show.getRating()));
                textViewRating.setVisibility(View.VISIBLE);
            } else {
                textViewRating.setVisibility(View.GONE);
            }

            if (show.getImageUrl() != null && !show.getImageUrl().isEmpty()) {
                Picasso.get()
                        .load(show.getImageUrl())
                        .fit()
                        .centerCrop()
                        .placeholder(R.drawable.ic_show_placeholder)
                        .error(R.drawable.ic_show_error)
                        .into(imageViewPoster);
            } else {
                imageViewPoster.setImageResource(R.drawable.ic_show_placeholder);
            }

            WatchStatus status = state.getWatchStatus();
            if (status == null) {
                textViewWatchStatus.setVisibility(View.GONE);
            } else {
                textViewWatchStatus.setVisibility(View.VISIBLE);
                textViewWatchStatus.setText(
                        status == WatchStatus.WATCHED
                                ? R.string.status_watched
                                : R.string.status_want_to_watch
                );
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onShowClick(show);
                }
            });
        }
    }
}
