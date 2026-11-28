package com.partpicker.ui;

import com.partpicker.model.Category;
import com.partpicker.model.Part;
import com.partpicker.model.Status;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

/** Modal dialog used both for adding and for editing a part. */
public final class PartDialog {

    private final TextField name = new TextField();
    private final ComboBox<Category> category = new ComboBox<>();
    private final ComboBox<Status> status = new ComboBox<>();
    private final TextField buyPrice = new TextField();
    private final TextField sellPrice = new TextField();
    private final TextField condition = new TextField();
    private final DatePicker purchaseDate = new DatePicker(LocalDate.now());
    private final DatePicker soldDate = new DatePicker();
    private final TextArea notes = new TextArea();
    private final Label error = new Label();

    private final Part existing;

    private PartDialog(Part existing) {
        this.existing = existing;
    }

    /** Shows the dialog. Pass {@code null} to create a new part. */
    public static Optional<Part> show(Window owner, Part existing) {
        return new PartDialog(existing).run(owner);
    }

    private Optional<Part> run(Window owner) {
        Dialog<Part> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(existing == null ? "Add part" : "Edit part");

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        category.getItems().addAll(Category.values());
        status.getItems().addAll(Status.values());
        category.setValue(Category.GPU);
        status.setValue(Status.IN_STOCK);
        condition.setPromptText("e.g. Used - like new, tested");
        notes.setPrefRowCount(3);
        error.setStyle("-fx-text-fill: #c0392b;");

        if (existing != null) {
            fill(existing);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        int r = 0;
        grid.addRow(r++, new Label("Name *"), name);
        grid.addRow(r++, new Label("Category"), category);
        grid.addRow(r++, new Label("Status"), status);
        grid.addRow(r++, new Label("Buy price (€) *"), buyPrice);
        grid.addRow(r++, new Label("Sell / asking price (€)"), sellPrice);
        grid.addRow(r++, new Label("Condition"), condition);
        grid.addRow(r++, new Label("Purchase date *"), purchaseDate);
        grid.addRow(r++, new Label("Sold date"), soldDate);
        grid.addRow(r++, new Label("Notes"), notes);
        name.setPrefWidth(300);

        VBox content = new VBox(10, grid, error);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);

        // Validate when Save is pressed; keep the dialog open if something is wrong.
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, ev -> {
            String problem = validate();
            if (problem != null) {
                error.setText(problem);
                ev.consume();
            }
        });

        dialog.setResultConverter(bt -> bt == saveType ? build() : null);
        return dialog.showAndWait();
    }

    private void fill(Part p) {
        name.setText(p.getName());
        category.setValue(p.getCategory());
        status.setValue(p.getStatus());
        buyPrice.setText(p.getBuyPrice().toPlainString());
        sellPrice.setText(p.getSellPrice() == null ? "" : p.getSellPrice().toPlainString());
        condition.setText(p.getCondition() == null ? "" : p.getCondition());
        purchaseDate.setValue(p.getPurchaseDate());
        soldDate.setValue(p.getSoldDate());
        notes.setText(p.getNotes() == null ? "" : p.getNotes());
    }

    private String validate() {
        if (name.getText() == null || name.getText().isBlank()) {
            return "Name is required.";
        }
        if (parsePrice(buyPrice.getText()) == null) {
            return "Buy price must be a number (0 or more).";
        }
        if (!sellPrice.getText().isBlank() && parsePrice(sellPrice.getText()) == null) {
            return "Sell price must be a number (0 or more).";
        }
        if (purchaseDate.getValue() == null) {
            return "Purchase date is required.";
        }
        if (status.getValue() == Status.SOLD && sellPrice.getText().isBlank()) {
            return "A sold part needs a sell price.";
        }
        if (soldDate.getValue() != null && soldDate.getValue().isBefore(purchaseDate.getValue())) {
            return "Sold date cannot be before the purchase date.";
        }
        return null;
    }

    /** Called only after {@link #validate()} succeeded. */
    private Part build() {
        Status st = status.getValue();
        BigDecimal sell = sellPrice.getText().isBlank() ? null : parsePrice(sellPrice.getText());
        LocalDate sold = null;
        if (st == Status.SOLD) {
            sold = soldDate.getValue() != null ? soldDate.getValue() : LocalDate.now();
        }
        return new Part(
                existing == null ? null : existing.getId(),
                name.getText().trim(),
                category.getValue(),
                st,
                parsePrice(buyPrice.getText()),
                sell,
                condition.getText().trim(),
                purchaseDate.getValue(),
                sold,
                notes.getText().trim());
    }

    /** Accepts "12.5" and "12,5". Returns null for invalid or negative input. */
    static BigDecimal parsePrice(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text.trim().replace(',', '.'));
            if (value.signum() < 0) {
                return null;
            }
            return value.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
