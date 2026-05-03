package org.example.carvanta.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import org.example.carvanta.component.AppControls;

import java.util.List;

public final class AuthPortalBuilder {

    private AuthPortalBuilder() {}

    public static AuthPortalBundle build() {
        Label feedback = new Label(" ");
        feedback.getStyleClass().add("feedback-soft");

        TextFlow brand = authWordmark();
        Label subtitle = new Label(
                "Reserve SUVs, sedans, hybrids, and EVs in seconds. Sign in or register to manage bookings.");
        subtitle.getStyleClass().add("auth-intro");
        subtitle.setWrapText(true);

        ToggleGroup gate = new ToggleGroup();
        ToggleButton tabLogin = new ToggleButton("Log in");
        ToggleButton tabSignup = new ToggleButton("Sign up");
        tabLogin.setToggleGroup(gate);
        tabSignup.setToggleGroup(gate);
        tabLogin.setSelected(true);
        tabLogin.getStyleClass().setAll("toggle-button", "pill-toggle");
        tabSignup.getStyleClass().setAll("toggle-button", "pill-toggle");

        HBox segment = new HBox(tabLogin, tabSignup);
        segment.setAlignment(Pos.CENTER_LEFT);
        segment.getStyleClass().add("segment-bar");

        TextField loginUser = AppControls.formField("Username");
        PasswordField loginPass = AppControls.secretField("Password");
        javafx.scene.layout.GridPane gpLogin =
                AppControls.labelledGrid(List.of(AppControls.fieldLabel("Username"), loginUser,
                        AppControls.fieldLabel("Password"), loginPass));

        TextField signUser = AppControls.formField("Choose a username");
        TextField signEmail = AppControls.formField("Email address");
        TextField signName = AppControls.formField("Your name");
        PasswordField signPass = AppControls.secretField("Password (min 4 chars)");
        PasswordField signAgain = AppControls.secretField("Confirm password");

        javafx.scene.layout.GridPane gpSignup = AppControls.labelledGrid(List.of(
                AppControls.fieldLabel("Username"), signUser,
                AppControls.fieldLabel("Email"), signEmail,
                AppControls.fieldLabel("Display name"), signName,
                AppControls.fieldLabel("Password"), signPass,
                AppControls.fieldLabel("Confirm"), signAgain));

        Button doLogin = AppControls.primaryButton("Sign in");
        doLogin.setMaxWidth(Double.MAX_VALUE);
        Button doSignup = AppControls.primaryButton("Create customer account");
        doSignup.setMaxWidth(Double.MAX_VALUE);

        VBox loginBlock = new VBox(14, gpLogin, doLogin);
        VBox signupBlock = new VBox(14, gpSignup, doSignup);

        StackPane stacked = new StackPane(loginBlock, signupBlock);
        stacked.setPrefWidth(380);

        Runnable syncForms = () -> {
            boolean loginOn = gate.getSelectedToggle() == tabLogin;
            loginBlock.setVisible(loginOn);
            loginBlock.setManaged(loginOn);
            signupBlock.setVisible(!loginOn);
            signupBlock.setManaged(!loginOn);
        };
        gate.selectedToggleProperty().addListener((obs, o, n) -> syncForms.run());
        syncForms.run();

        VBox dock = new VBox(20, brand, subtitle, segment, stacked, feedback);
        dock.setAlignment(Pos.TOP_LEFT);
        dock.getStyleClass().addAll("glass-panel", "auth-dock");

        Parent hero = buildAuthHeroPanel();

        HBox split = new HBox(hero, dock);
        split.getStyleClass().add("auth-split");
        split.setAlignment(Pos.CENTER);
        HBox.setHgrow(hero, Priority.ALWAYS);
        HBox.setHgrow(dock, Priority.NEVER);

        StackPane framed = new StackPane(split);
        framed.getStyleClass().add("auth-split-frame");

        StackPane root = new StackPane(framed);
        root.getStyleClass().add("auth-shell");
        root.setPadding(new Insets(28, 36, 28, 36));

        return new AuthPortalBundle(
                root,
                feedback,
                gate,
                tabLogin,
                tabSignup,
                loginUser,
                loginPass,
                signUser,
                signEmail,
                signName,
                signPass,
                signAgain,
                doLogin,
                doSignup);
    }

    private static Parent buildAuthHeroPanel() {
        Label eyebrow = new Label("CAR RENTAL PLATFORM");
        eyebrow.getStyleClass().add("auth-hero-eyebrow");

        Label headline = new Label("Keys to the road,\non your terms.");
        headline.getStyleClass().add("auth-hero-headline");
        headline.setWrapText(true);

        Label lead = new Label(
                "Browse categories, lock in daily rates, and track rentals — built for customers who want clarity, not clutter.");
        lead.getStyleClass().add("auth-hero-lead");
        lead.setWrapText(true);

        VBox bullets = new VBox(10,
                AppControls.authFeatureRow("Verified fleet inventory"),
                AppControls.authFeatureRow("Same-day pickup flows"),
                AppControls.authFeatureRow("Rental history & CSV exports"));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label trust = new Label("Trusted rentals · Carvanta");
        trust.getStyleClass().add("auth-hero-trust");

        VBox panel = new VBox(22, eyebrow, headline, lead, bullets, spacer, trust);
        panel.setPadding(new Insets(36, 40, 36, 40));
        panel.setAlignment(Pos.TOP_LEFT);
        panel.getStyleClass().add("auth-hero-panel");
        panel.setMinWidth(300);
        panel.setPrefWidth(380);
        return panel;
    }

    private static TextFlow authWordmark() {
        Text t1 = new Text("Carvanta");
        t1.getStyleClass().add("logo-wordmark");
        Text t2 = new Text(" Rentals");
        t2.getStyleClass().add("logo-accent-word");

        return new TextFlow(t1, t2);
    }

    public record AuthPortalBundle(
            StackPane root,
            Label feedback,
            ToggleGroup gate,
            ToggleButton tabLogin,
            ToggleButton tabSignup,
            TextField loginUser,
            PasswordField loginPass,
            TextField signUser,
            TextField signEmail,
            TextField signName,
            PasswordField signPass,
            PasswordField signAgain,
            Button doLogin,
            Button doSignup) {}
}
