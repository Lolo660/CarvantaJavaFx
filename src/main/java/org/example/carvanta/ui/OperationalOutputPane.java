package org.example.carvanta.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class OperationalOutputPane {

    private OperationalOutputPane() {}

    public static void render(VBox sink, String text) {
        sink.getChildren().clear();
        String raw = text == null ? "" : text.strip();
        if (raw.isEmpty()) {
            Label empty = new Label(
                    "Select an action — fleet tools, workflow modules, or exports — results appear here.");
            empty.setWrapText(true);
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.getStyleClass().add("results-placeholder");
            sink.getChildren().add(empty);
            return;
        }
        for (String line : raw.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            String trimmed = line.strip();
            if (trimmed.startsWith("===") && trimmed.endsWith("===") && trimmed.length() > 6) {
                String title = trimmed.substring(3, trimmed.length() - 3).strip();
                Label heading = new Label(title);
                heading.setWrapText(true);
                heading.setMaxWidth(Double.MAX_VALUE);
                heading.getStyleClass().add("results-section-header");
                sink.getChildren().add(heading);
                continue;
            }
            if (trimmed.startsWith("--- ") && trimmed.endsWith(" ---") && trimmed.length() > 8) {
                String sub = trimmed.substring(4, trimmed.length() - 4).strip();
                Label subLabel = new Label(sub);
                subLabel.getStyleClass().add("results-subsection-label");
                subLabel.setMaxWidth(Double.MAX_VALUE);
                sink.getChildren().add(subLabel);
                continue;
            }
            boolean metaLine =
                    trimmed.regionMatches(true, 0, "fleet total:", 0, 11)
                            || trimmed.regionMatches(true, 0, "vehicles listed:", 0, 16)
                            || trimmed.regionMatches(true, 0, "total log entries:", 0, 18)
                            || trimmed.regionMatches(true, 0, "export completed:", 0, 17)
                            || trimmed.regionMatches(true, 0, "csv export failed", 0, 17)
                            || trimmed.matches("(?i).*\\\\.*\\.(csv|CSV).*")
                            || trimmed.matches(".*/.+\\.(csv|CSV).*");

            if (metaLine) {
                Label lbl = new Label(trimmed);
                lbl.setWrapText(true);
                lbl.setMaxWidth(Double.MAX_VALUE);
                lbl.getStyleClass().add(lineLooksError(trimmed) ? "results-summary-line-error" : "results-summary-line");
                sink.getChildren().add(lbl);
                continue;
            }

            boolean errorRow = lineLooksError(trimmed);
            boolean tableHead =
                    trimmed.contains("Brand") && trimmed.contains("Model") && trimmed.contains("Status");
            boolean logNumbered = trimmed.matches("^\\d+\\.\\s+.+");
            boolean inventoryRow = line.startsWith("  ")
                    && trimmed.matches("^\\d+\\s+.+")
                    && !logNumbered;

            Region accent = new Region();
            accent.setPrefWidth(4);
            accent.setMinWidth(4);
            accent.setMaxWidth(4);
            accent.getStyleClass().add(errorRow ? "results-row-accent-error" : "results-row-accent-soft");

            Label lbl = new Label(trimmed);
            lbl.setWrapText(true);
            lbl.setMaxWidth(Double.MAX_VALUE);
            lbl.getStyleClass().add("results-row-text");
            accent.prefHeightProperty().bind(lbl.heightProperty());

            if (inventoryRow || logNumbered) {
                lbl.getStyleClass().add("results-mono-row");
            }
            if (tableHead && !inventoryRow) {
                lbl.getStyleClass().remove("results-row-text");
                lbl.getStyleClass().add("results-table-head");
            }

            HBox rowBox = new HBox(14, accent, lbl);
            rowBox.setAlignment(Pos.TOP_LEFT);
            rowBox.getStyleClass().add(errorRow ? "results-row results-row-error" : "results-row");
            HBox.setHgrow(lbl, Priority.ALWAYS);
            sink.getChildren().add(rowBox);
        }
    }

    private static boolean lineLooksError(String line) {
        String s = line.stripLeading();
        if (s.regionMatches(true, 0, "error", 0, 5)) {
            return true;
        }
        return s.startsWith("Input Error:")
                || s.regionMatches(true, 0, "unexpected", 0, 10);
    }
}
