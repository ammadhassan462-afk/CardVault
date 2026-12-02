package com.example.cardvault;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Tab 2: Displays favorite (pinned) cards from SQLite in a RecyclerView
 * with Context Menu and Popup Menu support.
 */
public class FavoritesFragment extends Fragment implements RefreshableTab {

    private RecyclerView rvFavorites;
    private View layoutEmptyFavorites;
    private CardAdapter cardAdapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        rvFavorites = view.findViewById(R.id.rvFavoriteCards);
        layoutEmptyFavorites = view.findViewById(R.id.layoutEmptyFavorites);

        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        cardAdapter = new CardAdapter(requireContext(),
                new CardAdapter.OnCardClickListener() {
                    @Override
                    public void onCardClick(Card card) {
                        CardActionHelper.openCardDetails(requireContext(), card);
                    }
                },
                new CardActionHelper.OnDataChangedListener() {
                    @Override
                    public void onDataChanged() {
                        notifyHostDataChanged();
                    }
                });
        rvFavorites.setAdapter(cardAdapter);
        registerForContextMenu(rvFavorites);

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public void refreshData() {
        if (dbHelper == null || rvFavorites == null) return;

        String sortOrder = DatabaseHelper.SORT_RECENT;
        if (getActivity() instanceof MainActivity) {
            sortOrder = ((MainActivity) getActivity()).getCurrentSortOrder();
        }

        List<Card> favorites = dbHelper.getFavoriteCards(sortOrder);
        if (favorites.isEmpty()) {
            rvFavorites.setVisibility(View.GONE);
            layoutEmptyFavorites.setVisibility(View.VISIBLE);
        } else {
            rvFavorites.setVisibility(View.VISIBLE);
            layoutEmptyFavorites.setVisibility(View.GONE);
            cardAdapter.setCards(favorites);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed() || cardAdapter == null) {
            return false;
        }
        Card selectedCard = cardAdapter.getContextMenuCard();
        if (CardActionHelper.handleContextMenuSelection(requireContext(), item, selectedCard,
                new CardActionHelper.OnDataChangedListener() {
                    @Override
                    public void onDataChanged() {
                        notifyHostDataChanged();
                    }
                })) {
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void notifyHostDataChanged() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshAllTabs();
        } else {
            refreshData();
        }
    }
}
