package com.example.cardvault;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

/**
 * Tab 3: Displays all card categories and their live SQLite counts using a ListView
 * powered by the custom CategoryAdapter. Tapping a category opens MyCardsActivity pre-filtered.
 */
public class CategoriesFragment extends Fragment implements RefreshableTab {

    private ListView lvCategories;
    private CategoryAdapter categoryAdapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categories, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        lvCategories = view.findViewById(R.id.lvCategories);
        categoryAdapter = new CategoryAdapter(requireContext());
        lvCategories.setAdapter(categoryAdapter);

        lvCategories.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View itemView, int position, long id) {
                CategorySummary selected = categoryAdapter.getItem(position);
                if (selected != null) {
                    Intent intent = new Intent(requireContext(), MyCardsActivity.class);
                    intent.putExtra(MyCardsActivity.EXTRA_INITIAL_CATEGORY, selected.getCategoryName());
                    startActivity(intent);
                }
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
        if (dbHelper == null || categoryAdapter == null || !isAdded()) return;
        String[] allCategories = getResources().getStringArray(R.array.card_categories);
        List<CategorySummary> summaries = dbHelper.getCategorySummaries(allCategories);
        categoryAdapter.setCategories(summaries);
    }
}
