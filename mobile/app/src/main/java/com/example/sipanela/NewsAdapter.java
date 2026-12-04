package com.example.sipanela;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sipanela.network.ApiUtils;

import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {

    private final Context context;
    private List<NewsItem> newsList;

    public NewsAdapter(Context context, List<NewsItem> newsList) {
        this.context = context;
        this.newsList = newsList;
    }

    public void updateList(List<NewsItem> newList) {
        this.newsList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NewsItem item = newsList.get(position);

        holder.tvBadgeCategory.setText(item.getCategoryBadge());
        if (item.getImageUrl() != null && !item.getImageUrl().trim().isEmpty()) {
            ApiUtils.loadPublicImage(context, item.getImageUrl(), holder.ivNewsImage, R.drawable.img_news_bnn);
        } else if (item.getImageResId() != 0) {
            holder.ivNewsImage.setImageResource(item.getImageResId());
        }
        holder.tvNewsTitle.setText(item.getTitle());
        holder.tvNewsMeta.setText(item.getAuthorAndDate());

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, NewsDetailActivity.class);
            intent.putExtra(NewsDetailActivity.EXTRA_ARTICLE_ID, item.getArticleId());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_TITLE, item.getTitle());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_BADGE, item.getCategoryBadge());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_META, item.getAuthorAndDate());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_IMAGE, item.getImageResId());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_IMAGE_URL, item.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return newsList != null ? newsList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivNewsImage;
        TextView tvBadgeCategory, tvNewsTitle, tvNewsMeta;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivNewsImage = itemView.findViewById(R.id.ivNewsImage);
            tvBadgeCategory = itemView.findViewById(R.id.tvBadgeCategory);
            tvNewsTitle = itemView.findViewById(R.id.tvNewsTitle);
            tvNewsMeta = itemView.findViewById(R.id.tvNewsMeta);
        }
    }
}
