package com.example.cardvault;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Home screen hub featuring:
 * - MaterialToolbar with Options Menu (Search, Add, Sort, Restore Samples, About, Logout)
 * - Navigation Drawer (DrawerLayout + NavigationView) for module access
 * - Tab Navigation (TabLayout + ViewPager2) with Overview, Favorites, and Categories tabs
 * - SQLite data integration via DatabaseHelper
 */
public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private DatabaseHelper dbHelper;
    private CardVaultAuthManager authManager;
    private String currentSortOrder = DatabaseHelper.SORT_RECENT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authManager = CardVaultAuthManager.getInstance(this);

        // Verify active session before displaying sensitive vault content
        if (!authManager.isLoggedIn()) {
            Intent loginIntent = new Intent(this, LoginActivity.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
            return;
        }

        // Ensure SQLite database and sample cards are safely initialized
        dbHelper = DatabaseHelper.getInstance(this);

        setContentView(R.layout.activity_main);

        // Setup Material Toolbar (enables Options Menu & Drawer hamburger icon)
        MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        // Setup Navigation Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.drawer_open,
                R.string.drawer_close
        );
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        // Populate Drawer Header with logged-in user info
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView tvEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
            if (tvName != null) {
                tvName.setText(authManager.getCurrentName());
            }
            if (tvEmail != null) {
                tvEmail.setText(authManager.getCurrentEmail());
            }
        }

        // Setup Tab Navigation (TabLayout + ViewPager2)
        TabLayout tabLayout = findViewById(R.id.tabLayoutMain);
        viewPager = findViewById(R.id.viewPagerMain);
        MainPagerAdapter pagerAdapter = new MainPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case MainPagerAdapter.TAB_FAVORITES:
                        tab.setText(R.string.tab_favorites);
                        break;
                    case MainPagerAdapter.TAB_CATEGORIES:
                        tab.setText(R.string.tab_categories);
                        break;
                    case MainPagerAdapter.TAB_OVERVIEW:
                    default:
                        tab.setText(R.string.tab_overview);
                        break;
                }
            }
        }).attach();

        // Sync Navigation Drawer selection with active tab
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == MainPagerAdapter.TAB_OVERVIEW) {
                    navigationView.setCheckedItem(R.id.drawer_dashboard);
                } else if (position == MainPagerAdapter.TAB_FAVORITES) {
                    navigationView.setCheckedItem(R.id.drawer_favorites);
                } else if (position == MainPagerAdapter.TAB_CATEGORIES) {
                    navigationView.setCheckedItem(R.id.drawer_categories);
                }
            }
        });
        navigationView.setCheckedItem(R.id.drawer_dashboard);

        // Close Navigation Drawer on Back press if open
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Setup Bottom Navigation (Assignment 2 continuity)
        NavigationHelper.setupBottomNavigation(this, NavigationHelper.Screen.HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAllTabs();
    }

    public String getCurrentSortOrder() {
        return currentSortOrder;
    }

    public void refreshAllTabs() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof RefreshableTab && fragment.isAdded()) {
                ((RefreshableTab) fragment).refreshData();
            }
        }
    }

    // ==================== Options Menu ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_options_search) {
            startActivity(new Intent(this, MyCardsActivity.class));
            return true;
        } else if (id == R.id.action_options_add) {
            startActivity(new Intent(this, AddCardActivity.class));
            return true;
        } else if (id == R.id.action_sort_recent) {
            currentSortOrder = DatabaseHelper.SORT_RECENT;
            refreshAllTabs();
            Toast.makeText(this, "Sorted by: Most Recent", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_name) {
            currentSortOrder = DatabaseHelper.SORT_NAME_ASC;
            refreshAllTabs();
            Toast.makeText(this, "Sorted by: Name (A–Z)", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_category) {
            currentSortOrder = DatabaseHelper.SORT_CATEGORY_ASC;
            refreshAllTabs();
            Toast.makeText(this, "Sorted by: Category", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_options_restore_samples) {
            boolean restored = dbHelper.restoreSampleCardsIfEmpty();
            Toast.makeText(this,
                    restored ? R.string.samples_restored_msg : R.string.samples_already_exist_msg,
                    Toast.LENGTH_SHORT).show();
            refreshAllTabs();
            return true;
        } else if (id == R.id.action_options_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_options_logout) {
            showLogoutConfirmationDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ==================== Navigation Drawer ====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.drawer_dashboard) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_OVERVIEW, true);
        } else if (id == R.id.drawer_favorites) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_FAVORITES, true);
        } else if (id == R.id.drawer_categories) {
            viewPager.setCurrentItem(MainPagerAdapter.TAB_CATEGORIES, true);
        } else if (id == R.id.drawer_all_cards) {
            startActivity(new Intent(this, MyCardsActivity.class));
        } else if (id == R.id.drawer_add_card) {
            startActivity(new Intent(this, AddCardActivity.class));
        } else if (id == R.id.drawer_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.drawer_logout) {
            showLogoutConfirmationDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_about)
                .setMessage(R.string.about_dialog_message)
                .setIcon(R.drawable.ic_cardvault_logo)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_msg)
                .setPositiveButton(R.string.action_logout, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        authManager.logout();
                        Toast.makeText(MainActivity.this, "Signed out of CardVault", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
