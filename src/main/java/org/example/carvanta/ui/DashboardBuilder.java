package org.example.carvanta.ui;

import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import javafx.beans.property.ReadOnlyObjectWrapper;

import javafx.collections.FXCollections;

import org.example.carvanta.component.AppControls;
import org.example.carvanta.model.Car;
import org.example.carvanta.model.CredentialStore;
import org.example.carvanta.model.FleetSortOption;

import java.util.function.Function;

public final class DashboardBuilder {

    private DashboardBuilder() {}

    private static <T> TableColumn<Car, T> carColumn(String title, Function<Car, T> value) {
        TableColumn<Car, T> col = new TableColumn<>(title);
        col.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(value.apply(cd.getValue())));
        return col;
    }

    public static DashboardUi build(
            CredentialStore.LoginSession session,
            Runnable onSignOut,
            SortedList<Car> fleetSortedView,
            FilteredList<Car> fleetFilteredView) {

        String chipText =
                !session.email().isBlank()
                        ? session.displayName() + " · " + session.email()
                        : session.displayName();
        Label chip = new Label(chipText);
        chip.setWrapText(true);
        chip.setMaxWidth(400);
        chip.getStyleClass().add("welcome-chip");

        Button signOut = AppControls.dashboardButton("Sign out");
        signOut.setOnAction(e -> onSignOut.run());

        Label eyebrow = new Label("OPERATIONS CONSOLE");
        eyebrow.getStyleClass().add("dashboard-eyebrow");
        Label pageTitle = new Label("Fleet management");
        pageTitle.getStyleClass().add("dashboard-page-title");
        Label pageSubtitle = new Label(
                "Maintain the fleet with structured CRUD tools, then process rentals and exports from linked modules.");
        pageSubtitle.getStyleClass().add("dashboard-page-subtitle");
        pageSubtitle.setWrapText(true);

        VBox titleBlock = new VBox(6, eyebrow, pageTitle, pageSubtitle);
        titleBlock.setMaxWidth(520);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox headerInner = new HBox(24, titleBlock, headerSpacer, chip, signOut);
        headerInner.setAlignment(Pos.CENTER_LEFT);
        headerInner.setPadding(new Insets(8, 0, 8, 0));

        VBox topBarBox = new VBox(headerInner);
        topBarBox.getStyleClass().add("dashboard-topbar");
        topBarBox.setPadding(new Insets(16, 28, 20, 28));

        Label fleetHeading = new Label("Fleet catalog");
        fleetHeading.getStyleClass().add("dashboard-workspaces-heading");

        Label fleetHint = new Label(
                "Use Add / Remove / Search / Sort on live inventory. Selection drives removal.");
        fleetHint.getStyleClass().add("results-subtitle");
        fleetHint.setWrapText(true);

        TableView<Car> fleetTable = new TableView<>();
        fleetTable.setItems(fleetSortedView);
        fleetTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        fleetTable.setMinHeight(180);
        fleetTable.setPrefHeight(220);

        fleetTable.getColumns().setAll(
                carColumn("ID", Car::getCarId),
                carColumn("Brand", Car::getBrand),
                carColumn("Model", Car::getModel),
                carColumn("Category", Car::getCategory),
                carColumn("Available", Car::isAvailable));
        fleetTable.getColumns().forEach(c -> c.setSortable(false));

        TextField addBrand = AppControls.formField("Brand");
        TextField addModel = AppControls.formField("Model");
        TextField addCategory = AppControls.formField("Category (e.g. SUV)");

        GridPane addGrid = AppControls.formGrid(120);
        AppControls.formRow(addGrid, 0, "Brand", addBrand);
        AppControls.formRow(addGrid, 1, "Model", addModel);
        AppControls.formRow(addGrid, 2, "Category", addCategory);

        Button btnAdd = AppControls.dashboardButton("Add");
        Button btnRemove = AppControls.dashboardButton("Remove");
        TextField searchField = AppControls.formField("Search ID, brand, model, category…");
        Button btnSearch = AppControls.dashboardButton("Search");
        ComboBox<FleetSortOption> sortCombo = new ComboBox<>(FXCollections.observableArrayList(FleetSortOption.values()));
        sortCombo.getSelectionModel().select(FleetSortOption.BY_ID);
        Button btnSort = AppControls.dashboardButton("Sort");

        var fleetActions =
                AppControls.dashboardActions(btnAdd, btnRemove, searchField, btnSearch, sortCombo, btnSort);

        Label fleetMessageLabel = new Label(" ");
        fleetMessageLabel.setWrapText(true);
        fleetMessageLabel.setMaxWidth(Double.MAX_VALUE);
        fleetMessageLabel.getStyleClass().add("feedback-soft");

        VBox fleetStack =
                new VBox(12, fleetHeading, fleetHint, fleetTable, addGrid, fleetActions, fleetMessageLabel);
        fleetStack.getStyleClass().add("fleet-panel");
        fleetStack.setPadding(new Insets(0, 0, 8, 0));

        VBox resultsBody = new VBox(12);
        resultsBody.setPadding(new Insets(8, 4, 12, 4));
        OperationalOutputPane.render(resultsBody, "");

        ScrollPane scroll = new ScrollPane(resultsBody);
        scroll.setFitToWidth(true);
        scroll.setMinHeight(220);
        scroll.setPrefHeight(320);
        scroll.getStyleClass().addAll("scroll-pane", "results-scroll");

        Button btnCategories = AppControls.dashboardButton("Full inventory report");
        Button btnCarsByCategory = AppControls.dashboardButton("Category lookup");
        TextField categoryField = AppControls.formField("Type: SUV, Electric, Hybrid, or Sedan");

        TextField carIdField = AppControls.formField("Car ID");
        TextField daysField = AppControls.formField("Rental duration (days)");

        Button btnRent = AppControls.dashboardButton("Confirm rental");
        Button btnReturn = AppControls.dashboardButton("Process return");

        TextField csvField = AppControls.formField("File name — e.g. rental-export.csv");

        Button btnHistory = AppControls.dashboardButton("View activity log");
        Button btnExport = AppControls.dashboardButton("Export to CSV");

        GridPane browseForm = AppControls.formGrid(140);
        AppControls.formRow(browseForm, 0, "Category filter", categoryField);

        var browseActions = AppControls.dashboardActions(btnCategories, btnCarsByCategory);

        VBox cardBrowse =
                AppControls.dashboardCard("Inventory", "Structured roster and category drill-down.", browseForm, browseActions);

        GridPane rentalForm = AppControls.formGrid(140);
        AppControls.formRow(rentalForm, 0, "Car ID", carIdField);
        AppControls.formRow(rentalForm, 1, "Days", daysField);

        var rentalActions = AppControls.dashboardActions(btnRent, btnReturn);

        VBox cardRental =
                AppControls.dashboardCard("Rentals", "Booking confirmation and checkout handling.", rentalForm, rentalActions);

        GridPane reportForm = AppControls.formGrid(140);
        AppControls.formRow(reportForm, 0, "Export target", csvField);

        var reportActions = AppControls.dashboardActions(btnHistory, btnExport);

        VBox cardReports =
                AppControls.dashboardCard("Insights", "Read-only ledger and downloadable exports.", reportForm, reportActions);

        GridPane cards = new GridPane();
        cards.setHgap(24);
        cards.setVgap(24);
        cards.getStyleClass().add("dashboard-workspace-grid");

        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(100.0 / 3.0);
        col.setMinWidth(260);
        col.setHgrow(Priority.ALWAYS);
        cards.getColumnConstraints().addAll(col, col, col);
        cards.add(cardBrowse, 0, 0);
        cards.add(cardRental, 1, 0);
        cards.add(cardReports, 2, 0);

        Label workspacesLabel = new Label("Workflow modules");
        workspacesLabel.getStyleClass().add("dashboard-workspaces-heading");

        Label outputHeader = new Label("Operational output");
        outputHeader.getStyleClass().add("results-title");

        Label outputHint = new Label(
                "Reports refresh here when you run inventory, rentals, insights, or export actions.");
        outputHint.getStyleClass().add("results-subtitle");
        outputHint.setWrapText(true);

        VBox outputHeading = new VBox(6, outputHeader, outputHint);

        VBox outputShell = new VBox(outputHeading, scroll);
        outputShell.getStyleClass().add("results-panel");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox outputSection = new VBox(12, outputShell);
        outputSection.getStyleClass().add("output-section");
        VBox.setVgrow(outputShell, Priority.ALWAYS);

        VBox mainStack = new VBox(16, fleetStack, workspacesLabel, cards, outputSection);
        mainStack.setPadding(new Insets(0, 28, 28, 28));
        VBox.setVgrow(outputSection, Priority.ALWAYS);
        mainStack.getStyleClass().add("dashboard-workspace");

        BorderPane outer = new BorderPane();
        outer.setCenter(mainStack);

        ScrollPane roomy = new ScrollPane(outer);
        roomy.setFitToWidth(true);
        roomy.getStyleClass().add("dashboard-scroll-outer");

        BorderPane dash = new BorderPane();
        dash.getStyleClass().add("dash-shell");
        dash.setPadding(new Insets(0));
        dash.setTop(topBarBox);
        dash.setCenter(roomy);

        return new DashboardUi(
                dash,
                fleetTable,
                fleetFilteredView,
                fleetSortedView,
                addBrand,
                addModel,
                addCategory,
                searchField,
                sortCombo,
                btnAdd,
                btnRemove,
                btnSearch,
                btnSort,
                fleetMessageLabel,
                categoryField,
                carIdField,
                daysField,
                csvField,
                btnCategories,
                btnCarsByCategory,
                btnRent,
                btnReturn,
                btnHistory,
                btnExport,
                resultsBody);
    }

    public record DashboardUi(
            BorderPane root,
            TableView<Car> fleetTable,
            FilteredList<Car> fleetFiltered,
            SortedList<Car> fleetSorted,
            TextField fleetBrandField,
            TextField fleetModelField,
            TextField fleetCategoryField,
            TextField fleetSearchField,
            ComboBox<FleetSortOption> fleetSortCombo,
            Button fleetAddButton,
            Button fleetRemoveButton,
            Button fleetSearchButton,
            Button fleetSortButton,
            Label fleetMessageLabel,
            TextField categoryLookupField,
            TextField rentalCarIdField,
            TextField rentalDaysField,
            TextField csvFileField,
            Button fullInventoryButton,
            Button categoryLookupButton,
            Button confirmRentalButton,
            Button processReturnButton,
            Button activityLogButton,
            Button exportCsvButton,
            VBox resultsBody) {}
}
