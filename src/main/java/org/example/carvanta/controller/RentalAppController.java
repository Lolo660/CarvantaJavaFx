package org.example.carvanta.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.example.carvanta.exceptions.CarNotAvailableException;
import org.example.carvanta.model.Car;
import org.example.carvanta.model.CarRentalSystem;
import org.example.carvanta.model.CredentialStore;
import org.example.carvanta.model.Customer;
import org.example.carvanta.model.FleetSortOption;
import org.example.carvanta.service.RentalManager;
import org.example.carvanta.ui.AppBackdrop;
import org.example.carvanta.ui.AuthPortalBuilder;
import org.example.carvanta.ui.DashboardBuilder;
import org.example.carvanta.ui.OperationalOutputPane;
import org.example.carvanta.view.Theme;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class RentalAppController {

    private final StackPane viewport = new StackPane();
    private final CredentialStore credentialStore = new CredentialStore();

    private RentalManager manager;
    private Customer customer;
    private Stage stage;
    private ObservableList<Car> fleetMaster;

    public void start(Stage primaryStage) {
        stage = primaryStage;
        viewport.getStyleClass().add("viewport-root");

        Label loading = new Label("Preparing fleet data…");
        loading.getStyleClass().add("auth-intro");
        StackPane loadingWrap = new StackPane(loading);
        viewport.getChildren().addAll(AppBackdrop.rentalBackdropLayer(viewport), loadingWrap);
        StackPane.setAlignment(loadingWrap, Pos.CENTER);

        Scene scene = themedScene(viewport);
        primaryStage.setTitle("Carvanta — Car rental");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
        primaryStage.show();

        CompletableFuture.supplyAsync(
                        () -> {
                            CarRentalSystem sys = new CarRentalSystem("cars-data.txt", "rental-history.txt");
                            RentalManager mgr = new RentalManager(sys);
                            mgr.bootstrapFleetFromDiskOrSeed();
                            return mgr;
                        })
                .whenComplete(
                        (mgr, err) ->
                                Platform.runLater(
                                        () -> {
                                            if (err != null) {
                                                viewport.getChildren().clear();
                                                Throwable cause =
                                                        err instanceof java.util.concurrent.CompletionException ce
                                                                ? ce.getCause()
                                                                : err;
                                                Label fail =
                                                        new Label(
                                                                "Fleet bootstrap failed: "
                                                                        + (cause != null
                                                                        ? cause.getMessage()
                                                                        : err.getMessage()));
                                                fail.setWrapText(true);
                                                viewport.getChildren()
                                                        .addAll(
                                                                AppBackdrop.rentalBackdropLayer(viewport),
                                                                new StackPane(fail));
                                                return;
                                            }
                                            manager = mgr;
                                            showAuthPortal();
                                        }));
    }

    private void showAuthPortal() {
        viewport.getChildren().clear();
        AuthPortalBuilder.AuthPortalBundle auth = AuthPortalBuilder.build();

        auth.doLogin()
                .setOnAction(
                        e -> {
                            auth.feedback().setText(" ");
                            var session =
                                    credentialStore.logIn(auth.loginUser().getText(), auth.loginPass().getText());
                            if (session.isEmpty()) {
                                auth.feedback().setText("We could not match that username and password.");
                                return;
                            }
                            enterPortal(session.get());
                            auth.loginPass().clear();
                        });

        auth.doSignup()
                .setOnAction(
                        e -> {
                            auth.feedback().setText(" ");
                            if (!auth.signPass().getText().equals(auth.signAgain().getText())) {
                                auth.feedback().setText("Those passwords don't match.");
                                return;
                            }
                            try {
                                CredentialStore.LoginSession session =
                                        credentialStore.signUp(
                                                auth.signUser().getText(),
                                                auth.signPass().getText(),
                                                auth.signName().getText(),
                                                auth.signEmail().getText());
                                auth.signPass().clear();
                                auth.signAgain().clear();
                                auth.signEmail().clear();
                                enterPortal(session);
                            } catch (IllegalArgumentException ex) {
                                auth.feedback().setText(ex.getMessage());
                            } catch (IllegalStateException ex) {
                                auth.feedback()
                                        .setText(
                                                "Could not save your account. Check that the app can write to its data folder.");
                            }
                        });

        viewport.getChildren().addAll(AppBackdrop.rentalBackdropLayer(viewport), auth.root());
        StackPane.setAlignment(auth.root(), Pos.CENTER);
    }

    private void enterPortal(CredentialStore.LoginSession session) {
        customer = new Customer(session.customerId(), session.displayName());
        fleetMaster = FXCollections.observableArrayList(manager.fleetSnapshot());
        FilteredList<Car> filtered = new FilteredList<>(fleetMaster, p -> true);
        SortedList<Car> sorted = new SortedList<>(filtered);
        sorted.setComparator(FleetSortOption.BY_ID.comparator());

        DashboardBuilder.DashboardUi dash =
                DashboardBuilder.build(session, () -> returnToGate(stage), sorted, filtered);

        dash.fleetSearchField().setPrefWidth(260);

        dash.fleetSearchButton()
                .setOnAction(
                        e -> {
                            String q = dash.fleetSearchField().getText();
                            dash.fleetFiltered()
                                    .setPredicate(car -> manager.fleetRowMatches(car, q));
                            dash.fleetMessageLabel()
                                    .setText(
                                            q == null || q.isBlank()
                                                    ? "Showing full fleet."
                                                    : "Search filter applied.");
                        });

        dash.fleetSortButton()
                .setOnAction(
                        e -> {
                            FleetSortOption opt =
                                    dash.fleetSortCombo().getSelectionModel().getSelectedItem();
                            if (opt != null) {
                                dash.fleetSorted().setComparator(opt.comparator());
                                dash.fleetMessageLabel()
                                        .setText(
                                                "Sorted: "
                                                        + opt.name()
                                                                .replace('_', ' ')
                                                                .toLowerCase()
                                                        + ".");
                            }
                        });

        dash.fleetAddButton()
                .setOnAction(
                        e -> {
                            String msg =
                                    manager.addVehicle(
                                            dash.fleetBrandField().getText(),
                                            dash.fleetModelField().getText(),
                                            dash.fleetCategoryField().getText());
                            dash.fleetMessageLabel().setText(msg);
                            refreshFleetMaster();
                            if (!msg.startsWith("Error")) {
                                dash.fleetBrandField().clear();
                                dash.fleetModelField().clear();
                                dash.fleetCategoryField().clear();
                            }
                        });

        dash.fleetRemoveButton()
                .setOnAction(
                        e -> {
                            Car sel = dash.fleetTable().getSelectionModel().getSelectedItem();
                            if (sel == null) {
                                dash.fleetMessageLabel()
                                        .setText("Select a vehicle row before removing.");
                                return;
                            }
                            String msg = manager.removeVehicle(sel.getCarId());
                            dash.fleetMessageLabel().setText(msg);
                            refreshFleetMaster();
                        });

        dash.fullInventoryButton()
                .setOnAction(
                        e ->
                                runReportAsync(
                                        () -> manager.getSystem().buildInventoryOverviewReport(),
                                        dash.resultsBody(),
                                        dash.fullInventoryButton()));

        dash.categoryLookupButton()
                .setOnAction(
                        e ->
                                runReportAsync(
                                        () ->
                                                manager.getSystem()
                                                        .buildCategoryFleetReport(
                                                                dash.categoryLookupField().getText()),
                                        dash.resultsBody(),
                                        dash.categoryLookupButton()));

        dash.confirmRentalButton().setOnAction(e -> handleRent(dash));
        dash.processReturnButton().setOnAction(e -> handleReturn(dash));

        dash.activityLogButton()
                .setOnAction(
                        e ->
                                runReportAsync(
                                        () -> manager.getSystem().buildActivityLogDisplay(),
                                        dash.resultsBody(),
                                        dash.activityLogButton()));

        dash.exportCsvButton()
                .setOnAction(
                        e -> {
                            String csvFileName = dash.csvFileField().getText().trim();
                            if (csvFileName.isEmpty()) {
                                OperationalOutputPane.render(
                                        dash.resultsBody(), "Enter a file name before exporting.");
                                return;
                            }
                            runReportAsync(
                                    () -> manager.getSystem().exportRentalHistoryCsvResult(csvFileName),
                                    dash.resultsBody(),
                                    dash.exportCsvButton());
                        });

        viewport.getChildren().clear();
        viewport.getChildren().addAll(AppBackdrop.rentalBackdropLayer(viewport), dash.root());
        stage.setTitle("Carvanta · Hello, " + session.displayName());
    }

    private void handleRent(DashboardBuilder.DashboardUi dash) {
        try {
            int id = Integer.parseInt(dash.rentalCarIdField().getText().trim());
            int days = Integer.parseInt(dash.rentalDaysField().getText().trim());
            String msg = manager.rent(customer, id, days);
            OperationalOutputPane.render(dash.resultsBody(), msg);
            refreshFleetMaster();
        } catch (CarNotAvailableException ex) {
            OperationalOutputPane.render(dash.resultsBody(), "Error: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            OperationalOutputPane.render(
                    dash.resultsBody(), "Input Error: enter valid numbers for Car ID and Days.");
        } catch (IllegalArgumentException ex) {
            OperationalOutputPane.render(dash.resultsBody(), "Input Error: " + ex.getMessage());
        }
    }

    private void handleReturn(DashboardBuilder.DashboardUi dash) {
        try {
            int rid = Integer.parseInt(dash.rentalCarIdField().getText().trim());
            String msg = manager.returnVehicle(rid);
            OperationalOutputPane.render(dash.resultsBody(), msg);
            refreshFleetMaster();
        } catch (NumberFormatException ex) {
            OperationalOutputPane.render(dash.resultsBody(), "Input Error: enter a valid Car ID.");
        } catch (IllegalArgumentException ex) {
            OperationalOutputPane.render(dash.resultsBody(), "Input Error: " + ex.getMessage());
        }
    }

    private void runReportAsync(Supplier<String> supplier, javafx.scene.layout.VBox resultsBody, javafx.scene.control.Button busyButton) {
        busyButton.setDisable(true);
        CompletableFuture.supplyAsync(supplier::get)
                .whenComplete(
                        (report, ex) ->
                                Platform.runLater(
                                        () -> {
                                            busyButton.setDisable(false);
                                            if (ex != null) {
                                                OperationalOutputPane.render(
                                                        resultsBody,
                                                        "Error: " + ex.getMessage());
                                            } else {
                                                OperationalOutputPane.render(resultsBody, report);
                                            }
                                        }));
    }

    private void refreshFleetMaster() {
        if (fleetMaster != null) {
            fleetMaster.setAll(manager.fleetSnapshot());
        }
    }

    private void returnToGate(Stage stageRef) {
        customer = null;
        fleetMaster = null;
        credentialStore.reload();
        viewport.getChildren().clear();
        showAuthPortal();
        stageRef.setTitle("Carvanta — Car rental");
    }

    private static Scene themedScene(javafx.scene.Parent root) {
        Scene scene = new Scene(root, 960, 700);
        scene.getStylesheets().add(Theme.stylesheetUrl());
        return scene;
    }
}
