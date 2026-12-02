package com.example.cardvault;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Tab 1: Overview dashboard displaying total saved cards, quick add button,
 * and recent cards in a RecyclerView with Context and Popup menus.
 */
public class OverviewFragment extends Fragment implements RefreshableTab {

    private TextView tvTotalCount;
    private View layoutEmptyRecent;
    private RecyclerView rvRecentCards;
    private CardAdapter cardAdapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        tvTotalCount = view.findViewById(R.id.tvTotalCardCount);
        layoutEmptyRecent = view.findViewById(R.id.layoutEmptyRecent);
        rvRecentCards = view.findViewById(R.id.rvRecentCards);
        Button btnQuickAdd = view.findViewById(R.id.btnQuickAddCard);
        TextView tvViewAll = view.findViewById(R.id.tvViewAllCards);

        rvRecentCards.setLayoutManager(new LinearLayoutManager(requireContext()));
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
        rvRecentCards.setAdapter(cardAdapter);
        registerForContextMenu(rvRecentCards);

        btnQuickAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireContext(), AddCardActivity.class));
            }
        });

        tvViewAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireContext(), MyCardsActivity.class));
            }
        });

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public void refreshData() {
        if (dbHelper == null || tvTotalCount == null) return;

        int totalCards = dbHelper.getCardCount();
        tvTotalCount.setText(String.valueOf(totalCards));

        String sortOrder = DatabaseHelper.SORT_RECENT;
        if (getActivity() instanceof MainActivity) {
            sortOrder = ((MainActivity) getActivity()).getCurrentSortOrder();
        }

        List<Card> recentCards = dbHelper.getRecentCards(6, sortOrder);
        if (recentCards.isEmpty()) {
            rvRecentCards.setVisibility(View.GONE);
            layoutEmptyRecent.setVisibility(View.VISIBLE);
        } else {
            rvRecentCards.setVisibility(View.VISIBLE);
            layoutEmptyRecent.setVisibility(View.GONE);
            cardAdapter.setCards(recentCards);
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
