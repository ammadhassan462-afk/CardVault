package com.example.cardvault;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * FragmentStateAdapter powering Tab Navigation (Overview, Favorites, Categories) in MainActivity.
 */
public class MainPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_OVERVIEW = 0;
    public static final int TAB_FAVORITES = 1;
    public static final int TAB_CATEGORIES = 2;

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_FAVORITES:
                return new FavoritesFragment();
            case TAB_CATEGORIES:
                return new CategoriesFragment();
            case TAB_OVERVIEW:
            default:
                return new OverviewFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
