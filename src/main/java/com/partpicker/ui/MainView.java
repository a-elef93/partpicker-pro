package com.partpicker.ui;

import com.partpicker.db.PartDao;
import com.partpicker.model.Category;
import com.partpicker.model.Part;
import com.partpicker.model.Status;
import com.partpicker.service.ProfitCalculator;
import com.partpicker.service.ProfitSummary;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Function;

/** The main window: toolbar (search/filter/CRUD), inventory table and profit summary. */
public class MainView {

    private final PartDao dao;
    private final ObservableList<Part> parts = FXCollections.observableArrayList();
    private final FilteredList<Part> filtered = new FilteredList<>(parts, p -> true);
    private final TableView<Part> table = new TableView<>();

    private final TextField search = new TextField();
    private final ComboBox<Category> categoryFilter = new ComboBox<>();
    private final ComboBox<Status> statusFilter = new ComboBox<>();
    private final Label stockLabel = new Label();
    private final Label soldLabel = new Label();
    private final Label profitLabel = new Label();

    private Stage stage;

    public MainView(PartDao dao) {
        this.dao = dao;
    }

    public Parent build(Stage stage) {
        this.stage = stage;

        BorderPane root = new BorderPane();
        root.setTop(buildToolbar());
        root.setCenter(buildTable());
        root.setBottom(buildSummaryBar());

        reload();
        return root;
    }

    // ---------------------------------------------------------------- toolbar

    private Parent buildToolbar() {
        search.setPromptText("Search name, condition, notes...");
        search.setPrefWidth(260);

        categoryFilter.getItems().add(null);
        categoryFilter.getItems().addAll(Category.values());
        statusFilter.getItems().add(null);
        statusFilter.getItems().addAll(Status.values());
        promptCell(categoryFilter, "All categories");
        promptCell(statusFilter, "All statuses");
        categoryFilter.setPromptText("All categories");
        statusFilter.setPromptText("All statuses");

        search.textProperty().addListener((o, a, b) -> applyFilters());
        categoryFilter.valueProperty().addListener((o, a, b) -> applyFilters());
        statusFilter.valueProperty().addListener((o, a, b) -> applyFilters());

        Button reset = new Button("Reset");
        reset.setOnAction(e -> {
            search.clear();
            categoryFilter.setValue(null);
            statusFilter.setValue(null);
        });

        Button add = new Button("+ Add part");
        add.setDefaultButton(true);
        add.setOnAction(e -> addPart());

        Button edit = new Button("Edit");
        edit.setOnAction(e -> editPart(table.getSelectionModel().getSelectedItem()));
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        Button delete = new Button("Delete");
        delete.setOnAction(e -> deletePart(table.getSelectionModel().getSelectedItem()));
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(8, search, categoryFilter, statusFilter, reset, spacer, add, edit, delete);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10));
        return bar;
    }

    /** Renders the null value as the selectable All option and the default prompt. */
    private static <T> void promptCell(ComboBox<T> box, String prompt) {
        box.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item == null ? prompt : item.toString());
            }
        });
        box.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? prompt : item.toString());
            }
        });
    }

    // ------------------------------------------------------------------ table

    private Parent buildTable() {
        table.getColumns().add(column("Name", Part::getName, 260));
        table.getColumns().add(column("Category", Part::getCategory, 110));
        table.getColumns().add(column("Status", Part::getStatus, 90));
        table.getColumns().add(column("Condition", Part::getCondition, 180));
        table.getColumns().add(moneyColumn("Buy", Part::getBuyPrice));
        table.getColumns().add(moneyColumn("Sell / ask", Part::getSellPrice));
        table.getColumns().add(moneyColumn("Profit", p -> p.profit().orElse(null)));
        table.getColumns().add(column("Purchased", Part::getPurchaseDate, 100));
        table.getColumns().add(column("Days in stock",
                p -> p.daysInStock(LocalDate.now()).orElse(null), 110));

        SortedList<Part> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setPlaceholder(new Label("No parts yet. Click \"+ Add part\" to start."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Stale (unsold for too long) rows get highlighted; double-click edits.
        table.setRowFactory(tv -> {
            TableRow<Part> row = new TableRow<>() {
                @Override
                protected void updateItem(Part p, boolean empty) {
                    super.updateItem(p, empty);
                    getStyleClass().remove("stale");
                    if (!empty && p != null && p.isStale(LocalDate.now())) {
                        getStyleClass().add("stale");
                    }
                }
            };
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    editPart(row.getItem());
                }
            });
            return row;
        });
        return table;
    }

    private <T> TableColumn<Part, T> column(String title, Function<Part, T> getter, double width) {
        TableColumn<Part, T> col = new TableColumn<>(title);
        col.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(getter.apply(cd.getValue())));
        col.setPrefWidth(width);
        return col;
    }

    private TableColumn<Part, BigDecimal> moneyColumn(String title, Function<Part, BigDecimal> getter) {
        TableColumn<Part, BigDecimal> col = column(title, getter, 95);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? "" : formatMoney(value));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
        return col;
    }

    // ---------------------------------------------------------------- summary

    private Parent buildSummaryBar() {
        for (Label l : new Label[]{stockLabel, soldLabel, profitLabel}) {
            l.getStyleClass().add("summary-value");
        }
        HBox bar = new HBox(30, stockLabel, soldLabel, profitLabel);
        bar.getStyleClass().add("summary-bar");
        bar.setPadding(new Insets(10, 15, 10, 15));
        return bar;
    }

    private void updateSummary() {
        ProfitSummary s = ProfitCalculator.summarize(parts);
        stockLabel.setText("In stock: " + s.unsoldCount() + " items (" + formatMoney(s.stockValueAtCost()) + " at cost)");
        soldLabel.setText("Sold: " + s.soldCount() + " items (" + formatMoney(s.revenue()) + " revenue)");
        profitLabel.setText("Realized profit: " + formatMoney(s.realizedProfit()));
        profitLabel.setStyle(s.realizedProfit().signum() < 0
                ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #1e8e3e;");
    }

    // ---------------------------------------------------------------- actions

    private void addPart() {
        PartDialog.show(stage, null).ifPresent(p -> {
            try {
                dao.insert(p);
                reload();
            } catch (SQLException ex) {
                showError("Could not save the part", ex);
            }
        });
    }

    private void editPart(Part selected) {
        if (selected == null) {
            return;
        }
        PartDialog.show(stage, selected).ifPresent(p -> {
            try {
                dao.update(p);
                reload();
            } catch (SQLException ex) {
                showError("Could not update the part", ex);
            }
        });
    }

    private void deletePart(Part selected) {
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getName() + "\"? This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.initOwner(stage);
        confirm.setHeaderText(null);
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try {
                dao.delete(selected.getId());
                reload();
            } catch (SQLException ex) {
                showError("Could not delete the part", ex);
            }
        });
    }

    private void reload() {
        try {
            parts.setAll(dao.findAll());
            updateSummary();
        } catch (SQLException ex) {
            showError("Could not load the inventory", ex);
        }
    }

    private void applyFilters() {
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        Category cat = categoryFilter.getValue();
        Status st = statusFilter.getValue();
        filtered.setPredicate(p ->
                (cat == null || p.getCategory() == cat)
                        && (st == null || p.getStatus() == st)
                        && (q.isEmpty() || matches(p, q)));
    }

    private static boolean matches(Part p, String q) {
        return contains(p.getName(), q) || contains(p.getCondition(), q) || contains(p.getNotes(), q);
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase().contains(q);
    }

    private static String formatMoney(BigDecimal value) {
        return String.format("%.2f €", value);
    }

    private void showError(String header, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
        alert.initOwner(stage);
        alert.setHeaderText(header);
        alert.showAndWait();
    }
}
