package example.oath.com.nytimessearch.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.Objects;
import java.util.function.Consumer;

import example.oath.com.nytimessearch.R;
import example.oath.com.nytimessearch.databinding.ItemArticleResultNoThumbnailBinding;
import example.oath.com.nytimessearch.databinding.ItemArticleResultWThumbnailBinding;
import example.oath.com.nytimessearch.databinding.ItemArticleTextBinding;
import example.oath.com.nytimessearch.models.Article;

public class ArticleRecyclerAdapter extends ListAdapter<Article, ArticleRecyclerAdapter.ViewHolder> {

    private static final int NO_THUMBNAIL = 0;
    private static final int THUMBNAIL = 1;

    private static final DiffUtil.ItemCallback<Article> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Article oldItem, @NonNull Article newItem) {
            return Objects.equals(oldItem.getWebUrl(), newItem.getWebUrl());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Article oldItem, @NonNull Article newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final Consumer<Article> onArticleClick;

    public ArticleRecyclerAdapter(Consumer<Article> onArticleClick) {
        super(DIFF);
        this.onArticleClick = onArticleClick;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemArticleTextBinding text;
        @Nullable
        private final ImageView image;

        ViewHolder(View itemView, @Nullable ImageView image) {
            super(itemView);
            this.text = ItemArticleTextBinding.bind(itemView);
            this.image = image;
        }

        void bind(Article article) {
            text.tvTitle.setText(article.getHeadline());
            text.tvSnippet.setText(article.getSnippet());
            text.tvNewsDesk.setText(article.getNewsDesk());
            text.tvNewsDesk.setVisibility(article.getNewsDesk() == null ? View.GONE : View.VISIBLE);
            if (image != null) {
                Glide.with(image)
                        .load(article.getThumbnailUrl())
                        .placeholder(R.color.image_placeholder)
                        .into(image);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ViewHolder holder;
        if (viewType == THUMBNAIL) {
            var binding = ItemArticleResultWThumbnailBinding.inflate(inflater, parent, false);
            holder = new ViewHolder(binding.getRoot(), binding.ivImage);
        } else {
            var binding = ItemArticleResultNoThumbnailBinding.inflate(inflater, parent, false);
            holder = new ViewHolder(binding.getRoot(), null);
        }
        holder.itemView.setOnClickListener(v -> {
            int position = holder.getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                onArticleClick.accept(getItem(position));
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getThumbnailUrl() == null ? NO_THUMBNAIL : THUMBNAIL;
    }
}
