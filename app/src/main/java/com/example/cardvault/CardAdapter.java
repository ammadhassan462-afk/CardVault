package com.example.cardvault;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView adapter for displaying saved cards from SQLite.
 * Supports item click, 3D viewer thumbnail tap, long-press Context Menu,
 * and 3-dot overflow Popup Menu.
 */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {

    public interface OnCardClickListener {
        void onCardClick(Card card);
    }

    private final Context context;
    private final List<Card> cardList = new ArrayList<>();
    private final OnCardClickListener listener;
    private final CardActionHelper.OnDataChangedListener dataChangedListener;
    private Card contextMenuCard;

    public CardAdapter(Context context, OnCardClickListener listener) {
        this(context, listener, null);
    }

    public CardAdapter(Context context, OnCardClickListener listener,
                       CardActionHelper.OnDataChangedListener dataChangedListener) {
        this.context = context;
        this.listener = listener;
        this.dataChangedListener = dataChangedListener;
    }

    public void setCards(List<Card> cards) {
        this.cardList.clear();
        if (cards != null) {
            this.cardList.addAll(cards);
        }
        notifyDataSetChanged();
    }

    /**
     * Returns the Card that was most recently long-pressed to open the Context Menu.
     */
    public Card getContextMenuCard() {
        return contextMenuCard;
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Card card = cardList.get(position);
        holder.bind(card);
    }

    @Override
    public int getItemCount() {
        return cardList.size();
    }

    class CardViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivThumbnail;
        private final TextView tvName;
        private final ImageView ivFavoriteStar;
        private final TextView tvCategory;
        private final TextView tvExpiry;
        private final TextView tvIdentifier;
        private final ImageButton btnCardMore;

        public CardViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivCardThumbnail);
            tvName = itemView.findViewById(R.id.tvCardName);
            ivFavoriteStar = itemView.findViewById(R.id.ivFavoriteStar);
            tvCategory = itemView.findViewById(R.id.tvCategoryBadge);
            tvExpiry = itemView.findViewById(R.id.tvCardExpiry);
            tvIdentifier = itemView.findViewById(R.id.tvCardIdentifier);
            btnCardMore = itemView.findViewById(R.id.btnCardMore);
        }

        public void bind(final Card card) {
            tvName.setText(card.getName());
            tvCategory.setText(card.getCategory());
            ivFavoriteStar.setVisibility(card.isFavorite() ? View.VISIBLE : View.GONE);

            // Expiry date
            if (card.getExpiryDate() != null && !card.getExpiryDate().trim().isEmpty()) {
                tvExpiry.setVisibility(View.VISIBLE);
                tvExpiry.setText("Exp: " + card.getExpiryDate().trim());
            } else {
                tvExpiry.setVisibility(View.GONE);
            }

            // Identifier
            if (card.getIdentifier() != null && !card.getIdentifier().trim().isEmpty()) {
                tvIdentifier.setVisibility(View.VISIBLE);
                tvIdentifier.setText(card.getDisplayIdentifier());
            } else {
                tvIdentifier.setVisibility(View.GONE);
            }

            // Image Thumbnail
            if (card.getImagePath() != null && !card.getImagePath().trim().isEmpty()) {
                Bitmap bitmap = ImageUtils.loadBitmap(context, card.getImagePath(), 150, 100);
                if (bitmap != null) {
                    ivThumbnail.setImageBitmap(bitmap);
                } else {
                    ivThumbnail.setImageResource(R.drawable.ic_card_placeholder);
                }
            } else {
                ivThumbnail.setImageResource(R.drawable.ic_card_placeholder);
            }

            // Tapping thumbnail directly opens Zoomed 3D Viewer
            ivThumbnail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, CardViewerActivity.class);
                    intent.putExtra(CardViewerActivity.EXTRA_CARD_ID, card.getId());
                    context.startActivity(intent);
                }
            });

            // Tapping card row opens Details
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onCardClick(card);
                    }
                }
            });

            // Long-pressing card row opens Context Menu
            itemView.setOnCreateContextMenuListener(new View.OnCreateContextMenuListener() {
                @Override
                public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
                    contextMenuCard = card;
                    menu.setHeaderTitle(card.getName());
                    MenuInflater inflater = new MenuInflater(context);
                    inflater.inflate(R.menu.menu_card_context, menu);
                    MenuItem favItem = menu.findItem(R.id.context_toggle_favorite);
                    if (favItem != null) {
                        favItem.setTitle(card.isFavorite()
                                ? R.string.menu_remove_favorite
                                : R.string.menu_add_favorite);
                    }
                }
            });

            // Tapping 3-dot button opens Popup Menu
            btnCardMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PopupMenu popupMenu = new PopupMenu(context, v);
                    popupMenu.getMenuInflater().inflate(R.menu.menu_card_popup, popupMenu.getMenu());
                    MenuItem favItem = popupMenu.getMenu().findItem(R.id.popup_toggle_favorite);
                    if (favItem != null) {
                        favItem.setTitle(card.isFavorite()
                                ? R.string.menu_remove_favorite
                                : R.string.menu_add_favorite);
                    }
                    popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            return CardActionHelper.handlePopupMenuSelection(
                                    context, item, card, dataChangedListener);
                        }
                    });
                    popupMenu.show();
                }
            });
        }
    }
}
