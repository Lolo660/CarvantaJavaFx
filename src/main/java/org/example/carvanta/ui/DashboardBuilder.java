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
import javafx.scene.layout.FlowPane;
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

public final class DashboardBuilder {

    private DashboardBuilder() {}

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

        TableColumn<Car, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getCarId()));
        TableColumn<Car, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getBrand()));
        TableColumn<Car, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getModel()));
        TableColumn<Car, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getCategory()));
        TableColumn<Car, Boolean> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().isAvailable()));
        fleetTable.getColumns().setAll(idCol, brandCol, modelCol, catCol, availCol);
        for (TableColumn<Car, ?> col : fleetTable.getColumns()) {
            col.setSortable(false);
        }

        TextField addBrand = AppControls.formField("Brand");
        TextField addModel = AppControls.formField("Model");
        TextField addCategory = AppControls.formField("Category (e.g. SUV)");

        GridPane addGrid = new GridPane();
        addGrid.getStyleClass().add("form-grid");
        addGrid.add(AppControls.fieldLabel("Brand"), 0, 0);
        addGrid.add(addBrand, 1, 0);
        addGrid.add(AppControls.fieldLabel("Model"), 0, 1);
        addGrid.add(addModel, 1, 1);
        addGrid.add(AppControls.fieldLabel("Category"), 0, 2);
        addGrid.add(addCategory, 1, 2);
        ColumnConstraints ag0 = new ColumnConstraints();
        ColumnConstraints ag1 = new ColumnConstraints();
        ag1.setHgrow(Priority.ALWAYS);
        ag1.setMinWidth(120);
        addGrid.getColumnConstraints().addAll(ag0, ag1);

        Button btnAdd = AppControls.dashboardButton("Add");
        Button btnRemove = AppControls.dashboardButton("Remove");
        TextField searchField = AppControls.formField("Search ID, brand, model, category…");
        Button btnSearch = AppControls.dashboardButton("Search");
        ComboBox<FleetSortOption> sortCombo = new ComboBox<>(FXCollections.observableArrayList(FleetSortOption.values()));
        sortCombo.getSelectionModel().select(FleetSortOption.BY_ID);
        Button btnSort = AppControls.dashboardButton("Sort");

        FlowPane fleetActions = new FlowPane();
        fleetActions.setHgap(10);
        fleetActions.setVgap(10);
        fleetActions.getChildren().addAll(btnAdd, btnRemove, searchField, btnSearch, sortCombo, btnSort);
        fleetActions.getStyleClass().add("dashboard-actions");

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

        GridPane browseForm = new GridPane();
        browseForm.getStyleClass().add("form-grid");
        browseForm.add(AppControls.fieldLabel("Category filter"), 0, 0);
        browseForm.add(categoryField, 1, 0);
        ColumnConstraints b0 = new ColumnConstraints();
        ColumnConstraints b1 = new ColumnConstraints();
        b1.setHgrow(Priority.ALWAYS);
        b1.setMinWidth(140);
        browseForm.getColumnConstraints().addAll(b0, b1);

        FlowPane browseActions = new FlowPane();
        browseActions.setHgap(10);
        browseActions.setVgap(10);
        browseActions.getChildren().addAll(btnCategories, btnCarsByCategory);
        browseActions.getStyleClass().add("dashboard-actions");

        VBox cardBrowse =
                AppControls.dashboardCard("Inventory", "Structured roster and category drill-down.", browseForm, browseActions);

        GridPane rentalForm = new GridPane();
        rentalForm.getStyleClass().add("form-grid");
        rentalForm.add(AppControls.fieldLabel("Car ID"), 0, 0);
        rentalForm.add(carIdField, 1, 0);
        rentalForm.add(AppControls.fieldLabel("Days"), 0, 1);
        rentalForm.add(daysField, 1, 1);
        ColumnConstraints r0 = new ColumnConstraints();
        ColumnConstraints r1 = new ColumnConstraints();
        r1.setHgrow(Priority.ALWAYS);
        r1.setMinWidth(140);
        rentalForm.getColumnConstraints().addAll(r0, r1);

        FlowPane rentalActions = new FlowPane();
        rentalActions.setHgap(10);
        rentalActions.setVgap(10);
        rentalActions.getChildren().addAll(btnRent, btnReturn);
        rentalActions.getStyleClass().add("dashboard-actions");

        VBox cardRental =
                AppControls.dashboardCard("Rentals", "Booking confirmation and checkout handling.", rentalForm, rentalActions);

        GridPane reportForm = new GridPane();
        reportForm.getStyleClass().add("form-grid");
        reportForm.add(AppControls.fieldLabel("Export target"), 0, 0);
        reportForm.add(csvField, 1, 0);
        ColumnConstraints rf0 = new ColumnConstraints();
        ColumnConstraints rf1 = new ColumnConstraints();
        rf1.setHgrow(Priority.ALWAYS);
        rf1.setMinWidth(140);
        reportForm.getColumnConstraints().addAll(rf0, rf1);

        FlowPane reportActions = new FlowPane();
        reportActions.setHgap(10);
        reportActions.setVgap(10);
        reportActions.getChildren().addAll(btnHistory, btnExport);
        reportActions.getStyleClass().add("dashboard-actions");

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
