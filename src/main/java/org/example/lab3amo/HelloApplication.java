package org.example.lab3amo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    private static final double A = 1.0;
    private static final double B = 3.0;
    private static final int NODES = 10;          // кількість вузлів
    private double[] xNodes;
    private double[] yNodes;
    private double[][] dd;

    private TextField inputXField;                 // поле введення x в ручному табі
    private TextArea outputArea;

    private LineChart<Number, Number> polyChart;
    private LineChart<Number, Number> errorChart;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Лабораторна №3 | Черненко Олександр");

        // Ініціалізація даних
        xNodes = NewtonInterpolation.generateNodes(A, B, NODES);
        yNodes = NewtonInterpolation.generateValues(xNodes, NewtonInterpolation::f);
        dd = NewtonInterpolation.dividedDifferences(xNodes, yNodes);

        TabPane tabPane = new TabPane();

        Tab manualTab = new Tab("Ручне обчислення", createManualPane());
        manualTab.setClosable(false);

        Tab analysisTab = new Tab("Аналіз", createAnalysisPane());
        analysisTab.setClosable(false);

        tabPane.getTabs().addAll(manualTab, analysisTab);

        Scene scene = new Scene(tabPane, 1000, 700);
        stage.setScene(scene);
        stage.show();
    }

    private BorderPane createManualPane() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));

        inputXField = new TextField();
        inputXField.setPromptText("Введіть x (в межах [1, 3])");

        Button btnCompute = new Button("Обчислити");
        btnCompute.setStyle("-fx-font-weight: bold; -fx-base: #b6e7c9;");
        btnCompute.setOnAction(e -> computeManual());

        HBox topBox = new HBox(10, new Label("x ="), inputXField, btnCompute);
        topBox.setPadding(new Insets(10, 0, 10, 0));

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(400);
        outputArea.setFont(javafx.scene.text.Font.font("Monospaced", 12));

        VBox centerBox = new VBox(10, topBox, new Label("Результати:"), outputArea);
        pane.setCenter(centerBox);

        return pane;
    }

    private void computeManual() {
        try {
            double x = Double.parseDouble(inputXField.getText().replace(",", "."));
            if (x < A || x > B) {
                showAlert("Увага", "x має бути в межах [1, 3]");
                return;
            }

            double[] polyVals = NewtonInterpolation.evaluateAllDegrees(x, xNodes, dd);
            double exact = NewtonInterpolation.f(x);
            double[][] errors = NewtonInterpolation.errorEstimates(polyVals);

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Точне значення f(%.5f) = %.10f\n\n", x, exact));
            sb.append("Степінь\tP_k(x)\t\tΔ_k\t\tδ_k\n");
            for (int k = 0; k < polyVals.length; k++) {
                sb.append(String.format("%d\t%.10f", k, polyVals[k]));
                if (k >= 1) {
                    sb.append(String.format("\t%.2e", errors[0][k]));
                } else {
                    sb.append("\t\t");
                }
                if (k >= 2) {
                    if (Double.isFinite(errors[1][k]))
                        sb.append(String.format("\t%.3f", errors[1][k]));
                    else
                        sb.append("\t\t");
                }
                sb.append("\n");
            }
            outputArea.setText(sb.toString());

        } catch (NumberFormatException ex) {
            showAlert("Помилка", "Некоректне число!");
        }
    }

    private BorderPane createAnalysisPane() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(15));

        Button btnPlot = new Button("Побудувати графіки");
        btnPlot.setStyle("-fx-font-weight: bold; -fx-base: #add8e6;");
        btnPlot.setOnAction(e -> plotGraphs());

        HBox topBox = new HBox(btnPlot);
        topBox.setPadding(new Insets(10));

        // Графік 1: Інтерполяційний многочлен vs точна функція
        NumberAxis xAxis1 = new NumberAxis(A, B, 0.5);
        xAxis1.setLabel("x");
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("f(x)");
        polyChart = new LineChart<>(xAxis1, yAxis1);
        polyChart.setTitle("Інтерполяційний многочлен (степінь 9) та точна функція");
        polyChart.setCreateSymbols(false);
        polyChart.setAnimated(false);

        // Графік 2: Оцінки похибки Δ_k (будуватиметься для x з ручного табу)
        NumberAxis xAxis2 = new NumberAxis(0, 9, 1);
        xAxis2.setLabel("Степінь k");
        NumberAxis yAxis2 = new NumberAxis();
        yAxis2.setLabel("log10(|Δ_k|)");
        errorChart = new LineChart<>(xAxis2, yAxis2);
        errorChart.setTitle("Логарифм оцінки похибки |P_k - P_{k-1}|");
        errorChart.setCreateSymbols(true);
        errorChart.setAnimated(false);

        VBox centerBox = new VBox(10, polyChart, errorChart);
        pane.setTop(topBox);
        pane.setCenter(centerBox);

        return pane;
    }

    private void plotGraphs() {
        // 1. Побудова графіка функції та многочлена (не залежить від x)
        XYChart.Series<Number, Number> exactSeries = new XYChart.Series<>();
        exactSeries.setName("Точна f(x)");
        XYChart.Series<Number, Number> polySeries = new XYChart.Series<>();
        polySeries.setName("Інтерполяційний многочлен (степінь 9)");

        int points = 200;
        double step = (B - A) / (points - 1);
        for (int i = 0; i < points; i++) {
            double x = A + i * step;
            double exact = NewtonInterpolation.f(x);
            double poly = NewtonInterpolation.evaluateNewton(x, xNodes, dd, NODES - 1);
            exactSeries.getData().add(new XYChart.Data<>(x, exact));
            polySeries.getData().add(new XYChart.Data<>(x, poly));
        }

        polyChart.getData().clear();
        polyChart.getData().addAll(exactSeries, polySeries);

        // 2. Отримання x з ручного введення
        double xForError;
        try {
            String text = inputXField.getText().trim();
            if (text.isEmpty()) throw new NumberFormatException();
            xForError = Double.parseDouble(text.replace(",", "."));
            if (xForError < A || xForError > B) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            // Якщо x некоректний, використовуємо середину інтервалу (2.0) і попереджаємо
            xForError = 2.0;
            showAlert("Попередження", "Некоректне або відсутнє значення x. Використано x = 2.0 для графіка похибки.");
        }

        // Обчислення оцінок похибки для вибраного x
        double[] polyVals = NewtonInterpolation.evaluateAllDegrees(xForError, xNodes, dd);
        double[][] errors = NewtonInterpolation.errorEstimates(polyVals);

        XYChart.Series<Number, Number> deltaSeries = new XYChart.Series<>();
        deltaSeries.setName(String.format("log10(|Δ_k|) при x = %.3f", xForError));
        for (int k = 1; k < polyVals.length; k++) {
            double delta = errors[0][k];
            if (delta > 0) {
                deltaSeries.getData().add(new XYChart.Data<>(k, Math.log10(delta)));
            } else {
                deltaSeries.getData().add(new XYChart.Data<>(k, -20)); // дуже мале значення
            }
        }

        errorChart.setTitle("Логарифм оцінки похибки |P_k - P_{k-1}| (x = " + String.format("%.3f", xForError) + ")");
        errorChart.getData().clear();
        errorChart.getData().add(deltaSeries);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
