package org.example.carvanta.ui;

import javafx.beans.binding.Bindings;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public final class AppBackdrop {

    private AppBackdrop() {}

    public static Pane rentalBackdropLayer(Region sizeSource) {
        Pane pane = new Pane();
        pane.getStyleClass().add("rental-backdrop");
        pane.prefWidthProperty().bind(sizeSource.widthProperty());
        pane.prefHeightProperty().bind(sizeSource.heightProperty());
        pane.setMouseTransparent(true);

        Circle cPrimary = accentOrb(280, "#0A2540", 0.06);
        Circle cSecondary = accentOrb(200, "#1D4ED8", 0.12);
        Circle cGold = accentOrb(140, "#FACC15", 0.14);

        cPrimary.centerXProperty().bind(Bindings.multiply(sizeSource.widthProperty(), 0.85));
        cPrimary.centerYProperty().bind(Bindings.multiply(sizeSource.heightProperty(), 0.15));

        cSecondary.centerXProperty().bind(Bindings.multiply(sizeSource.widthProperty(), 0.12));
        cSecondary.centerYProperty().bind(Bindings.multiply(sizeSource.heightProperty(), 0.72));

        cGold.centerXProperty().bind(Bindings.multiply(sizeSource.widthProperty(), 0.55));
        cGold.centerYProperty().bind(Bindings.multiply(sizeSource.heightProperty(), 0.48));

        pane.getChildren().addAll(cPrimary, cSecondary, cGold);
        return pane;
    }

    private static Circle accentOrb(double radius, String hex, double opacity) {
        Circle c = new Circle(radius);
        c.setFill(Color.web(hex, opacity));
        c.setStroke(Color.TRANSPARENT);
        return c;
    }
}
