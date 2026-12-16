cat << 'EOF' > CurrencyConverterApp.java
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CurrencyConverterApp extends Application {

    private final CurrencyConverter converter = new CurrencyConverter();
    private final ObservableList<ConversionRecord> historyItems = FXCollections.observableArrayList();

    private ComboBox<String> currencyBox;
    private ToggleGroup directionGroup;
    private RadioButton foreignToTwdRadio;
    private RadioButton twdToForeignRadio;
    private TextField amountField;
    private TextField rateField;
    private Label resultValueLabel;
    private Label formulaLabel;
    private Label statusLabel;
    private ListView<ConversionRecord> historyListView;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JavaFX 匯率轉換器");

        VBox root = new VBox(14);
        root.setPadding(new Insets(18));

        Label titleLabel = new Label("匯率轉換器（JavaFX）");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox quickCurrencyBar = new HBox(8);
        quickCurrencyBar.setAlignment(Pos.CENTER_LEFT);
        quickCurrencyBar.getChildren().add(new Label("快速幣別："));

        currencyBox = new ComboBox<>();
        currencyBox.getItems().addAll(converter.getDefaultRates().keySet());
        currencyBox.setValue("USD");

        for (String code : converter.getDefaultRates().keySet()) {
            Button quickBtn = new Button(code);
            quickBtn.setOnAction(e -> {
                currencyBox.setValue(code);
                rateField.setText(String.valueOf(converter.getDefaultRate(code)));
                statusLabel.setText("已帶入 " + code + " 預設匯率");
            });
            quickCurrencyBar.getChildren().add(quickBtn);
        }

        currencyBox.setOnAction(e -> {
            String selected = currencyBox.getValue();
            if (selected != null) {
                rateField.setText(String.valueOf(converter.getDefaultRate(selected)));
            }
        });

        directionGroup = new ToggleGroup();
        foreignToTwdRadio = new RadioButton("外幣 → 新台幣");
        twdToForeignRadio = new RadioButton("新台幣 → 外幣");
        foreignToTwdRadio.setToggleGroup(directionGroup);
        twdToForeignRadio.setToggleGroup(directionGroup);
        foreignToTwdRadio.setSelected(true);

        directionGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> updateInputHints());

        HBox directionBox = new HBox(14, new Label("換算方向："), foreignToTwdRadio, twdToForeignRadio);
        directionBox.setAlignment(Pos.CENTER_LEFT);

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);

        amountField = new TextField("100");
        rateField = new TextField(String.valueOf(converter.getDefaultRate("USD")));

        formGrid.add(new Label("輸入金額："), 0, 0);
        formGrid.add(amountField, 1, 0);
        formGrid.add(new Label("匯率（1 外幣 = ? TWD）："), 0, 1);
        formGrid.add(rateField, 1, 1);
        GridPane.setHgrow(amountField, Priority.ALWAYS);
        GridPane.setHgrow(rateField, Priority.ALWAYS);

        Button convertButton = new Button("開始換算");
        convertButton.setDefaultButton(true);
        convertButton.setOnAction(e -> handleConvert());

        Button copyButton = new Button("複製結果數字");
        copyButton.setOnAction(e -> handleCopyResult());

        Button clearHistoryButton = new Button("清除紀錄");
        clearHistoryButton.setOnAction(e -> {
            historyItems.clear();
            statusLabel.setText("已清除換算歷史紀錄");
        });

        HBox actionBar = new HBox(10, convertButton, copyButton, clearHistoryButton);

        VBox resultBox = new VBox(6);
        resultBox.setPadding(new Insets(12));
        resultBox.setStyle("-fx-background-color: #f4f6f9; -fx-background-radius: 8;");

        resultValueLabel = new Label("換算結果：--");
        resultValueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        formulaLabel = new Label("計算公式：尚未進行換算");
        resultBox.getChildren().addAll(resultValueLabel, formulaLabel);

        Label historyTitle = new Label("換算歷史紀錄");
        historyTitle.setStyle("-fx-font-weight: bold;");
        historyListView = new ListView<>(historyItems);
        historyListView.setPrefHeight(150);

        statusLabel = new Label("就緒：請輸入金額與匯率後按下「開始換算」");

        updateInputHints();

        root.getChildren().addAll(
                titleLabel,
                quickCurrencyBar,
                currencyBox,
                directionBox,
                formGrid,
                actionBar,
                resultBox,
                historyTitle,
                historyListView,
                statusLabel
        );

        Scene scene = new Scene(root, 520, 560);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateInputHints() {
        String code = (currencyBox.getValue() != null) ? currencyBox.getValue() : "外幣";
        if (foreignToTwdRadio.isSelected()) {
            amountField.setPromptText("輸入 " + code + " 金額");
        } else {
            amountField.setPromptText("輸入 TWD 金額");
        }
    }

    private void handleConvert() {
        try {
            double amount = converter.parsePositiveNumber(amountField.getText(), "金額");
            double rate = converter.parsePositiveNumber(rateField.getText(), "匯率");

            CurrencyConverter.Direction direction = foreignToTwdRadio.isSelected()
                    ? CurrencyConverter.Direction.FOREIGN_TO_TWD
                    : CurrencyConverter.Direction.TWD_TO_FOREIGN;

            ConversionRecord record = converter.convert(currencyBox.getValue(), direction, amount, rate);

            String targetUnit = (direction == CurrencyConverter.Direction.FOREIGN_TO_TWD)
                    ? "TWD"
                    : record.toString().split("\\|")[1].trim().split(" ")[record.toString().split("\\|")[1].trim().split(" ").length - 1];

            resultValueLabel.setText(String.format("換算結果：%,.2f %s", record.getOutputAmount(), targetUnit));
            formulaLabel.setText("計算公式：" + record.getFormula());
            historyItems.add(0, record);
            statusLabel.setText("換算成功");
        } catch (IllegalArgumentException ex) {
            statusLabel.setText("輸入錯誤：" + ex.getMessage());
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("輸入提醒");
            alert.setHeaderText(null);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private void handleCopyResult() {
        if (historyItems.isEmpty()) {
            statusLabel.setText("目前沒有可複製的換算結果");
            return;
        }
        String plainNumber = String.format("%.2f", historyItems.get(0).getOutputAmount());
        ClipboardContent content = new ClipboardContent();
        content.putString(plainNumber);
        Clipboard.getSystemClipboard().setContent(content);
        statusLabel.setText("已複製結果數字：" + plainNumber);
    }

    public static void main(String[] args) {
        launch(args);
    }
}