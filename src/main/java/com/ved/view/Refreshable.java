package com.ved.view;

/**
 * A page that reloads its data each time it is opened from the menu.
 * MainFrame calls refresh() without knowing which page it is (Ch.8: polymorphism).
 */
public interface Refreshable {

    void refresh();
}
