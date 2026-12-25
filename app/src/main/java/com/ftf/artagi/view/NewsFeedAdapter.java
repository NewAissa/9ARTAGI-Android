package com.ftf.artagi.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.model.NewsFeedItem;
import com.ftf.artagi.model.NewsFeedItem.Attachment;
import com.ftf.artagi.util.ImageLoader;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** News cards: thumbnail (with play badge for videos), category, title, summary, date. */
public class NewsFeedAdapter extends RecyclerView.Adapter<NewsFeedAdapter.VH> {

    public interface Listener {
        void onOpen(NewsFeedItem item);
    }

    private final Context context;
    private final Listener listener;

    private List<NewsFeedItem> items = new ArrayList<>();

    public NewsFeedAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<NewsFeedItem> list) {
        items = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(context).inflate(R.layout.item_news_feed, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        NewsFeedItem n = items.get(position);
        h.tvCategory.setText(NewsFeedItem.prettyCategory(n.getCategory()));
        h.tvTitle.setText(n.getTitle());
        h.tvSummary.setText(n.getSummary());
        h.tvDate.setText(DateFormat.getLongDateFormat(context).format(new Date(n.getPublishedAt())));

        ImageLoader.load(context, n.getCoverUri(), n.isCoverVideo(), h.ivCover, 400);
        int photos = n.count(Attachment.IMAGE);
        int videos = n.count(Attachment.VIDEO);
        h.ivPlay.setVisibility(videos > 0 ? View.VISIBLE : View.GONE);

        StringBuilder info = new StringBuilder();

        if (photos > 0) info.append(String.format(Locale.getDefault(), context.getString(R.string.nf_photos), photos));
        if (videos > 0) {
            if (info.length() > 0) info.append(" · ");
            info.append(String.format(Locale.getDefault(), context.getString(R.string.nf_videos), videos));
        }
        h.tvMediaInfo.setText(info);
        h.tvMediaInfo.setVisibility(info.length() > 0 ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> listener.onOpen(n));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivCover;
        final TextView ivPlay;
        final TextView tvCategory, tvTitle, tvSummary, tvDate, tvMediaInfo;

        @SuppressLint("WrongViewCast")
        VH(@NonNull View v) {
            super(v);
            ivCover = v.findViewById(R.id.ivCover);
            ivPlay = v.findViewById(R.id.ivPlay);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSummary = v.findViewById(R.id.tvSummary);
            tvDate = v.findViewById(R.id.tvDate);
            tvMediaInfo = v.findViewById(R.id.tvMediaInfo);
        }
    }
}