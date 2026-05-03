package org.example.carvanta.view;

import java.util.Objects;

public final class Theme {

    private Theme() {
    }

    public static String stylesheetUrl() {
        return Objects.requireNonNull(
                Theme.class.getResource("carvanta-theme.css"),
                "carvanta-theme.css").toExternalForm();
    }
}
