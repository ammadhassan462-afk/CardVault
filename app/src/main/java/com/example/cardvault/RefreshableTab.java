package com.example.cardvault;

/**
 * Implemented by tab fragments inside MainActivity so all tabs stay synchronized
 * whenever SQLite data or sort order changes.
 */
public interface RefreshableTab {
    void refreshData();
}
