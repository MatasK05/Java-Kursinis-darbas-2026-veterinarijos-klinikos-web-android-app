package com.mkam.kursinis.desktop;

import javafx.scene.control.Tab;

//every section of the main window
public interface RefreshableTab {
    Tab getTab();

    void refresh();
}
