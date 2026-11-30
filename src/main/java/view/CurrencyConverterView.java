package view;

import controller.CurrencyConverterController;
import datasource.MariaDbJpaConnection;
import entity.Currency;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.util.List;

public class CurrencyConverterView extends Application {
    private final TextField amountField = new TextField();
    private final TextField resultField = new TextField();
    private final ChoiceBox<Currency> sourceChoice = new ChoiceBox<>();
    private final ChoiceBox<Currency> targetChoice = new ChoiceBox<>();
    private final Label errorLabel = new Label();

    private final Label addErrorLabel = new Label();

    @Override
    public void start(Stage stage) {
        CurrencyConverterController controller = new CurrencyConverterController(this);

        Label instructions = new Label("Enter an amount, choose the currencies, and click Convert.");
        instructions.setWrapText(true);

        Label amountLabel = new Label("Amount");
        amountLabel.setLabelFor(amountField);
        amountField.setPromptText("For example, 12.50");
        VBox amountBox = new VBox(4, amountLabel, amountField);

        Label sourceLabel = new Label("From currency");
        sourceLabel.setLabelFor(sourceChoice);
        sourceChoice.setMaxWidth(Double.MAX_VALUE);
        VBox sourceBox = new VBox(4, sourceLabel, sourceChoice);

        Label targetLabel = new Label("To currency");
        targetLabel.setLabelFor(targetChoice);
        targetChoice.setMaxWidth(Double.MAX_VALUE);
        VBox targetBox = new VBox(4, targetLabel, targetChoice);

        HBox currencyRow = new HBox(12, sourceBox, targetBox);
        HBox.setHgrow(sourceBox, Priority.ALWAYS);
        HBox.setHgrow(targetBox, Priority.ALWAYS);

        Button convertButton = new Button("Convert");
        convertButton.setOnAction(event -> controller.convert());

        Button addButton = new Button("Add currency");
        addButton.setOnAction(event -> showAddCurrencyWindow(stage, controller));

        Label resultLabel = new Label("Converted amount");
        resultLabel.setLabelFor(resultField);
        resultField.setEditable(false);
        VBox resultBox = new VBox(4, resultLabel, resultField);

        errorLabel.getStyleClass().add("error");
        errorLabel.setWrapText(true);
        Label rateNote = new Label("Exchange rates are read from the database.");

        VBox layout = new VBox(12, instructions, amountBox, currencyRow,
                new HBox(12, convertButton, addButton), resultBox, errorLabel, rateNote);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 540, 460);
        scene.getStylesheets().add("style.css");

        stage.setTitle("Currency Converter");
        stage.setScene(scene);
        stage.show();
        controller.loadCurrencies();
    }

    private void showAddCurrencyWindow(Stage owner, CurrencyConverterController controller) {
        Stage newStage = new Stage();
        newStage.initOwner(owner);
        newStage.initModality(Modality.WINDOW_MODAL);
        newStage.setTitle("Add currency");

        TextField codeField = new TextField();
        codeField.setPromptText("For example, AUD");
        TextField nameField = new TextField();
        nameField.setPromptText("For example, Australian dollar");
        TextField rateField = new TextField();
        rateField.setPromptText("Currency units for 1 EUR");
        addErrorLabel.setText("");
        addErrorLabel.setWrapText(true);
        addErrorLabel.getStyleClass().add("error");

        Button saveButton = new Button("Save");
        saveButton.setOnAction(event -> {
            boolean saved = controller.addCurrency(
                    codeField.getText(), nameField.getText(), rateField.getText());
            if (saved) {
                newStage.close();
            }
        });
        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(event -> newStage.close());

        VBox layout = new VBox(10, new Label("Currency code (3 letters)"), codeField,
                new Label("Currency name"), nameField,
                new Label("Exchange rate: currency units for 1 EUR"), rateField,
                new HBox(10, saveButton, cancelButton), addErrorLabel);
        layout.setPadding(new Insets(20));
        Scene scene = new Scene(layout, 440, 350);
        scene.getStylesheets().add("style.css");
        newStage.setScene(scene);
        newStage.showAndWait();
        // This line runs after the window closes, so new currencies appear immediately.
        controller.loadCurrencies();
    }

    public void showAddError(String message) {
        addErrorLabel.setText(message);
    }

    public void setCurrencies(List<Currency> currencies) {
        sourceChoice.getItems().setAll(currencies);
        targetChoice.getItems().setAll(currencies);
        if (currencies.isEmpty()) {
            showError("No currencies found in the database. Run the 7.1 setup script.");
            return;
        }
        sourceChoice.getSelectionModel().select(0);
        targetChoice.getSelectionModel().select(currencies.size() > 1 ? 1 : 0);
        errorLabel.setText("");
    }

    @Override
    public void stop() {
        MariaDbJpaConnection.terminate();
    }

    public String getAmount() {
        return amountField.getText();
    }

    public Currency getSourceCurrency() {
        return sourceChoice.getValue();
    }

    public Currency getTargetCurrency() {
        return targetChoice.getValue();
    }

    public void showResult(String result) {
        resultField.setText(result);
        errorLabel.setText("");
    }

    public void showError(String message) {
        resultField.clear();
        errorLabel.setText(message);
    }
}
