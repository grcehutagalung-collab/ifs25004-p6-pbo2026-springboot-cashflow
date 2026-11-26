package org.delcom.ifs18000springbootcashflow.framework.view;

import com.vaadin.flow.component.grid.Grid;

/** Gaya grid yang konsisten. */
public final class GridStyles {
    private GridStyles() {
    }

    public static void apply(Grid<?> grid) {
        grid.addClassName("cf-grid");
        grid.addThemeName("row-stripes");
        grid.setAllRowsVisible(false);
    }
}
