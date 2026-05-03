package org.example.carvanta.component;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public final class AppControls {

    private AppControls() {}

    public static Label fieldLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        return l;
    }

    public static TextField formField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    public static PasswordField secretField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        return pf;
    }

    public static GridPane labelledGrid(List<Node> pairSequence) {
        GridPane g = new GridPane();
        g.getStyleClass().add("form-grid");
        int row = 0;
        for (int i = 0; i + 1 < pairSequence.size(); i += 2) {
            g.add(pairSequence.get(i), 0, row);
            Node field = pairSequence.get(i + 1);
            g.add(field, 1, row);
            row++;
        }
        ColumnConstraints c0 = new ColumnConstraints();
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        c1.setMinWidth(180);
        g.getColumnConstraints().addAll(c0, c1);
        return g;
    }

    public static Button primaryButton(String label) {
        Button b = new Button(label);
        b.getStyleClass().setAll("button", "btn");
        return b;
    }

    public static Button dashboardButton(String label) {
        Button b = new Button(label);
        b.getStyleClass().setAll("button", "btn", "btn-dashboard");
        return b;
    }

    public static VBox dashboardCard(String kicker, String heading, Region... rows) {
        Label k = new Label(kicker);
        k.getStyleClass().add("section-kicker");
        Label h = new Label(heading);
        h.getStyleClass().add("section-heading");
        VBox box = new VBox();
        box.getStyleClass().addAll("card", "dashboard-module");
        box.getChildren().add(k);
        box.getChildren().add(h);
        box.getChildren().addAll(rows);
        return box;
    }

    public static HBox authFeatureRow(String text) {
        Label dot = new Label("●");
        dot.getStyleClass().add("auth-feature-bullet");
        Label body = new Label(text);
        body.getStyleClass().add("auth-feature-text");
        body.setWrapText(true);
        HBox row = new HBox(12, dot, body);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public static GridPane formGrid(int growColumnMinWidth) {
        GridPane g = new GridPane();
        g.getStyleClass().add("form-grid");
        ColumnConstraints left = new ColumnConstraints();
        ColumnConstraints right = new ColumnConstraints();
        right.setHgrow(Priority.ALWAYS);
        right.setMinWidth(growColumnMinWidth);
        g.getColumnConstraints().addAll(left, right);
        return g;
    }

    public static void formRow(GridPane grid, int row, String label, Node field) {
        grid.add(fieldLabel(label), 0, row);
        grid.add(field, 1, row);
    }

    public static FlowPane dashboardActions(Node... children) {
        FlowPane pane = new FlowPane(10, 10, children);
        pane.getStyleClass().add("dashboard-actions");
        return pane;
    }
}
