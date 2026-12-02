package com.example.cardvault;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

/**
 * Shared helper that executes item-level actions triggered from Card Popup Menus
 * and Card Context Menus (View Details, 3D Viewer, Edit, Copy ID, Share, Favorite, Delete).
 */
public class CardActionHelper {

    public interface OnDataChangedListener {
        void onDataChanged();
    }

    public static void openCardDetails(Context context, Card card) {
        Intent intent = new Intent(context, CardDetailsActivity.class);
        intent.putExtra(CardDetailsActivity.EXTRA_CARD_ID, card.getId());
        context.startActivity(intent);
    }

    public static void openCard3DViewer(Context context, Card card) {
        Intent intent = new Intent(context, CardViewerActivity.class);
        intent.putExtra(CardViewerActivity.EXTRA_CARD_ID, card.getId());
        context.startActivity(intent);
    }

    public static void openEditCard(Context context, Card card) {
        Intent intent = new Intent(context, AddCardActivity.class);
        intent.putExtra(AddCardActivity.EXTRA_CARD_ID, card.getId());
        context.startActivity(intent);
    }

    public static void copyIdentifier(Context context, Card card) {
        String id = card.getIdentifier().trim();
        if (id.isEmpty()) {
            Toast.makeText(context, "This card has no identifier saved.", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Card Identifier", id);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show();
        }
    }

    public static void shareCardSummary(Context context, Card card) {
        StringBuilder summary = new StringBuilder();
        summary.append(card.getName()).append(" (").append(card.getCategory()).append(")");
        if (!card.getIdentifier().trim().isEmpty()) {
            summary.append("\nID: ").append(card.getDisplayIdentifier());
        }
        if (!card.getExpiryDate().trim().isEmpty()) {
            summary.append("\nExpiry: ").append(card.getExpiryDate());
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "CardVault: " + card.getName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, summary.toString());
        context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.menu_share_card)));
    }

    public static void toggleFavorite(Context context, Card card, OnDataChangedListener listener) {
        boolean newState = !card.isFavorite();
        DatabaseHelper.getInstance(context).setFavorite(card.getId(), newState);
        card.setFavorite(newState);
        Toast.makeText(context,
                newState ? R.string.added_to_favorites : R.string.removed_from_favorites,
                Toast.LENGTH_SHORT).show();
        if (listener != null) {
            listener.onDataChanged();
        }
    }

    public static void confirmAndDeleteCard(final Context context, final Card card, final OnDataChangedListener listener) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setIcon(R.drawable.ic_delete)
                .setPositiveButton(R.string.action_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (card.getImagePath() != null && !card.getImagePath().isEmpty()) {
                            ImageUtils.deleteImage(context, card.getImagePath());
                        }
                        DatabaseHelper.getInstance(context).deleteCard(card.getId());
                        Toast.makeText(context, R.string.card_deleted_success, Toast.LENGTH_SHORT).show();
                        if (listener != null) {
                            listener.onDataChanged();
                        }
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    /**
     * Handles Context Menu item selections for a Card.
     */
    public static boolean handleContextMenuSelection(Context context, MenuItem item, Card card, OnDataChangedListener listener) {
        if (card == null) {
            return false;
        }
        int itemId = item.getItemId();
        if (itemId == R.id.context_view_details) {
            openCardDetails(context, card);
            return true;
        } else if (itemId == R.id.context_edit_card) {
            openEditCard(context, card);
            return true;
        } else if (itemId == R.id.context_toggle_favorite) {
            toggleFavorite(context, card, listener);
            return true;
        } else if (itemId == R.id.context_delete_card) {
            confirmAndDeleteCard(context, card, listener);
            return true;
        }
        return false;
    }

    /**
     * Handles Popup Menu item selections for a Card.
     */
    public static boolean handlePopupMenuSelection(Context context, MenuItem item, Card card, OnDataChangedListener listener) {
        if (card == null) {
            return false;
        }
        int itemId = item.getItemId();
        if (itemId == R.id.popup_view_3d) {
            openCard3DViewer(context, card);
            return true;
        } else if (itemId == R.id.popup_copy_id) {
            copyIdentifier(context, card);
            return true;
        } else if (itemId == R.id.popup_share_card) {
            shareCardSummary(context, card);
            return true;
        } else if (itemId == R.id.popup_toggle_favorite) {
            toggleFavorite(context, card, listener);
            return true;
        } else if (itemId == R.id.popup_edit_card) {
            openEditCard(context, card);
            return true;
        } else if (itemId == R.id.popup_delete_card) {
            confirmAndDeleteCard(context, card, listener);
            return true;
        }
        return false;
    }
}
