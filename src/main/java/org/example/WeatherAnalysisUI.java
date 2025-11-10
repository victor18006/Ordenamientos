package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class WeatherAnalysisUI extends Application {

    private static final String CSV_PATH = "weatherHistory.csv";

    private ComboBox<String> columnComboBox;
    private Button runSortsButton;
    private Button showCsvButton;
    private Button showSortedButton;
    private BarChart<String, Number> chart;
    private TableView<SortResult> resultsTable;
    private Label statsLabel; // Agregar referencia al label

    private Map<String, double[]> columns;
    private CSVColumnar csvData;
    private Map<String, Double[]> sortedResults = new LinkedHashMap<>();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Análisis de Datos Climáticos - Comparador de Algoritmos de Ordenamiento");

        // Cargar datos
        loadWeatherData();

        // Crear controles
        createControls();
        createChart();
        createTables();

        // Layout principal
        BorderPane root = new BorderPane();
        root.setTop(createTopPanel());
        root.setCenter(createCenterPanel());
        root.setBottom(createBottomPanel());

        Scene scene = new Scene(root, 1200, 690);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadWeatherData() {
        try {
            csvData = new CSVColumnar(CSV_PATH);
            WeatherData wd = new WeatherData(csvData);
            columns = new LinkedHashMap<>();
            columns.put("Temperatura (C)", wd.getTemperatures());
            columns.put("Temperatura Aparente (C)", wd.getApparentTemps());
            columns.put("Humedad", wd.getHumidity());
            columns.put("Visibilidad (km)", wd.getVisibility());
            columns.put("Cobertura de Nubes", wd.getCloudCover());
            columns.put("Presión (milibares)", wd.getPressure());

            // Agregar columnas enteras para Radix Sort
            columns.put("Wind Bearing (degrees)", Arrays.stream(wd.getWindBearings()).asDoubleStream().toArray());

        } catch (IOException ex) {
            showError("Error cargando el CSV: " + ex.getMessage());
            Platform.exit();
        }
    }

    private void createControls() {
        columnComboBox = new ComboBox<>();
        columnComboBox.getItems().addAll(columns.keySet());
        columnComboBox.setValue("Temperatura (C)");
        columnComboBox.setPrefWidth(200);

        runSortsButton = new Button("Ejecutar Ordenamientos");
        runSortsButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        runSortsButton.setOnAction(e -> runSortAndPlot());

        showCsvButton = new Button("Ver Datos CSV");
        showCsvButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        showCsvButton.setOnAction(e -> showCsvData());

        showSortedButton = new Button("Ver Resultados Ordenados");
        showSortedButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        showSortedButton.setOnAction(e -> showSortedResults());
    }

    private void createChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tiempo (nanosegundos)");

        chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Comparación de Tiempos de Ordenamiento");
        chart.setLegendVisible(true);
        chart.setAnimated(false);

        chart.setCategoryGap(20);    // Espacio entre grupos de algoritmos
        chart.setBarGap(5);         // Espacio entre barras del mismo grupo
    }

    private void createTables() {
        // Tabla para resultados
        resultsTable = new TableView<>();
        TableColumn<SortResult, String> algoCol = new TableColumn<>("Algoritmo");
        algoCol.setCellValueFactory(new PropertyValueFactory<>("algorithm"));
        algoCol.setPrefWidth(150);

        TableColumn<SortResult, String> timeCol = new TableColumn<>("Tiempo (ns / ms)");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
        timeCol.setPrefWidth(200);

        TableColumn<SortResult, String> statusCol = new TableColumn<>("Estado");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(150);

        resultsTable.getColumns().addAll(algoCol, timeCol, statusCol);
    }

    private HBox createTopPanel() {
        HBox topPanel = new HBox(10);
        topPanel.setPadding(new Insets(15));
        topPanel.setAlignment(Pos.CENTER_LEFT);
        topPanel.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("Columna a analizar:");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        topPanel.getChildren().addAll(titleLabel, columnComboBox, runSortsButton,
                showCsvButton, showSortedButton);
        return topPanel;
    }

    private BorderPane createCenterPanel() {
        BorderPane center = new BorderPane();
        center.setPadding(new Insets(10));

        // Gráfica en el centro
        center.setCenter(chart);

        // Tabla de resultados abajo
        VBox resultsBox = new VBox(10);
        resultsBox.setPadding(new Insets(10));
        Label resultsLabel = new Label("Resultados de Tiempos (System.nanoTime() / System.currentTimeMillis()):");
        resultsLabel.setStyle("-fx-font-weight: bold;");
        resultsBox.getChildren().addAll(resultsLabel, resultsTable);
        center.setBottom(resultsBox);

        resultsTable.setPrefHeight(200);

        return center;
    }

    private VBox createBottomPanel() {
        VBox bottomPanel = new VBox(10);
        bottomPanel.setPadding(new Insets(15));
        bottomPanel.setStyle("-fx-background-color: #e8e8e8;");

        Label infoLabel = new Label("Información del Dataset:");
        infoLabel.setStyle("-fx-font-weight: bold;");

        statsLabel = new Label(); // Inicializar la referencia
        updateStatsLabel();

        bottomPanel.getChildren().addAll(infoLabel, statsLabel);
        return bottomPanel;
    }

    private void updateStatsLabel() {
        if (!columns.isEmpty() && columnComboBox.getValue() != null) {
            String selected = columnComboBox.getValue();
            double[] data = columns.get(selected);
            statsLabel.setText(String.format(
                    "Columna: %s | Registros: %,d | Valores únicos: %,d",
                    selected, data.length, Arrays.stream(data).distinct().count()
            ));
        }
    }

    private void runSortAndPlot() {
        String selected = columnComboBox.getValue();
        if (selected == null) {
            showWarning("Selecciona una columna primero");
            return;
        }

        double[] base = columns.get(selected);
        Double[] boxed = Arrays.stream(base).boxed().toArray(Double[]::new);

        // LOS 7 ALGORITMOS REQUERIDOS - CON NOMBRES EN ESPAÑOL
        String[] algorithms = {
                "QuickSort", "MergeSort", "ShellSort", "Selección Directa",
                "RadixSort", "Arrays.sort", "Arrays.parallelSort"
        };

        long[] timesNano = new long[algorithms.length];
        long[] timesMillis = new long[algorithms.length];
        String[] status = new String[algorithms.length];
        sortedResults.clear();

        // Actualizar UI - CORREGIDO: usar el método directo
        updateStatsLabel();

        // Crear series de datos para la gráfica
        XYChart.Series<String, Number> seriesNano = new XYChart.Series<>();
        seriesNano.setName("Tiempos (nanosegundos) - System.nanoTime()");

        XYChart.Series<String, Number> seriesMillis = new XYChart.Series<>();
        seriesMillis.setName("Tiempos (milisegundos) - System.currentTimeMillis()");

        // Actualizar tabla de resultados
        ObservableList<SortResult> resultsData = FXCollections.observableArrayList();

        for (int i = 0; i < algorithms.length; i++) {
            Double[] arr = boxed.clone();

            // MEDICIÓN CON AMBOS MÉTODOS - ANTES de ejecutar
            long startTimeNano = System.nanoTime();
            long startTimeMillis = System.currentTimeMillis();

            try {
                switch (algorithms[i]) {
                    case "QuickSort":
                        algoritmosSorts.quickSort(arr);
                        break;
                    case "Selección Directa":
                        algoritmosSorts.selectionSort(arr);
                        break;
                    case "ShellSort":
                        algoritmosSorts.shellSort(arr);
                        break;
                    case "MergeSort":
                        algoritmosSorts.mergeSort(arr);
                        break;
                    case "RadixSort":
                        // Convertir Double[] a Integer[] para Radix Sort
                        Integer[] intArr = Arrays.stream(arr).map(Double::intValue).toArray(Integer[]::new);
                        algoritmosSorts.radixSort(intArr);
                        // Convertir de vuelta a Double[]
                        for (int j = 0; j < arr.length; j++) {
                            arr[j] = intArr[j].doubleValue();
                        }
                        break;
                    case "Arrays.sort":
                        Arrays.sort(arr);
                        break;
                    case "Arrays.parallelSort":
                        Arrays.parallelSort(arr);
                        break;
                }

                // MEDICIÓN CON AMBOS MÉTODOS - DESPUÉS de ejecutar
                long endTimeNano = System.nanoTime();
                long endTimeMillis = System.currentTimeMillis();

                // CALCULAR DIFERENCIAS
                timesNano[i] = endTimeNano - startTimeNano;
                timesMillis[i] = endTimeMillis - startTimeMillis;
                status[i] = "Éxito";
                sortedResults.put(algorithms[i], arr);

                // CONVERTIR MILISEGUNDOS A NANOSEGUNDOS PARA COMPARACIÓN VISUAL
                double tiempoNano = timesNano[i]; // Ya está en nanosegundos
                double tiempoMillisEnNano = timesMillis[i] * 1_000_000.0; // Convertir milisegundos a nanosegundos

                // Agregar a las gráficas CON LA MISMA UNIDAD (nanosegundos)
                seriesNano.getData().add(new XYChart.Data<>(algorithms[i], tiempoNano));
                seriesMillis.getData().add(new XYChart.Data<>(algorithms[i], tiempoMillisEnNano));

            } catch (Exception ex) {
                timesNano[i] = -1;
                timesMillis[i] = -1;
                status[i] = "Error: " + ex.getMessage();
                System.err.println("Error en " + algorithms[i] + ": " + ex.getMessage());
                ex.printStackTrace();
            }

            // Agregar a la tabla de resultados
            String timeDisplayNano = timesNano[i] >= 0 ?
                    String.format("%,d ns", timesNano[i]) : "N/A";
            String timeDisplayMillis = timesMillis[i] >= 0 ?
                    String.format("%,d ms", timesMillis[i]) : "N/A";

            resultsData.add(new SortResult(
                    algorithms[i],
                    timeDisplayNano + " / " + timeDisplayMillis,
                    status[i]
            ));
        }

        // Actualizar gráfica
        chart.getData().clear();
        chart.getData().addAll(seriesNano, seriesMillis);

        applyChartStyles();

        // Actualizar tabla
        resultsTable.setItems(resultsData);

        showInfo("Ordenamientos completados para: " + selected + "\n" +
                "Se utilizaron ambos métodos: System.nanoTime() y System.currentTimeMillis()");
    }

    private void showCsvData() {
        try {
            CSVViewerWindow viewer = new CSVViewerWindow(csvData);
            viewer.show();
        } catch (Exception ex) {
            showError("Error mostrando datos CSV: " + ex.getMessage());
        }
    }

    private void showSortedResults() {
        if (sortedResults.isEmpty()) {
            showWarning("Primero ejecuta los ordenamientos");
            return;
        }

        SortedResultsWindow viewer = new SortedResultsWindow(sortedResults);
        viewer.show();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Advertencia");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Clase interna para mostrar resultados en tabla
    public static class SortResult {
        private final String algorithm;
        private final String time;
        private final String status;

        public SortResult(String algorithm, String time, String status) {
            this.algorithm = algorithm;
            this.time = time;
            this.status = status;
        }

        public String getAlgorithm() { return algorithm; }
        public String getTime() { return time; }
        public String getStatus() { return status; }
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void applyChartStyles() {
        Platform.runLater(() -> {
            // Define colores por serie (ajusta si quieres otros hex)
            String colorNano   = "#0d0dd9"; // para la serie de nanosegundos
            String colorMillis = "#05eaf2"; // para la serie de milisegundos

            // Para cada serie en el chart aplicamos el color a las barras (data nodes)
            for (XYChart.Series<String, Number> series : chart.getData()) {
                String serieName = series.getName() == null ? "" : series.getName().toLowerCase();
                String color = serieName.contains("nanosegundos") ? colorNano : colorMillis;

                // Aplicar estilo a cada barra (cada data node)
                for (XYChart.Data<String, Number> data : series.getData()) {
                    Node node = data.getNode();
                    if (node != null) {
                        // -fx-bar-fill colorea la propia barra
                        node.setStyle("-fx-bar-fill: " + color + ";");
                        // algunos nodos internos pueden necesitar background también
                        try {
                            Node inner = node.lookup(".chart-bar");
                            if (inner != null) inner.setStyle("-fx-background-color: " + color + ";");
                        } catch (Exception ignored) {}
                    }
                }

                // También colorear el "símbolo" de la leyenda correspondiente (el cuadrado pequeño)
                // Buscamos en la leyenda cada item y lo emparejamos por texto
                Node legend = chart.lookup(".chart-legend");
                if (legend != null) {
                    for (Node legendItem : legend.lookupAll(".chart-legend-item")) {
                        // dentro del item, localizar la etiqueta (label) que contiene el nombre de la serie
                        Node labelNode = legendItem.lookup(".label");
                        if (labelNode instanceof Label) {
                            Label lbl = (Label) labelNode;
                            if (lbl.getText() != null && lbl.getText().equals(series.getName())) {
                                // localizar el símbolo/rectángulo de la leyenda y aplicar estilo
                                for (Node sym : legendItem.lookupAll(".chart-legend-item-symbol")) {
                                    sym.setStyle("-fx-background-color: " + color + "; -fx-border-color: " + color + ";");
                                }
                                // break; // si quieres salir temprano cuando lo encuentres
                            }
                        }
                    }
                }
            }

            // Mantener la intención anterior: negritas en etiquetas del eje X
            applyBoldAxisLabels();
        });
    }

    private void applyBoldAxisLabels() {
        // Buscar y aplicar negritas a las etiquetas del eje X (nombres de algoritmos)
        for (Node node : chart.lookupAll(".axis-tick-mark")) {
            // Esto afecta las marcas del eje, no el texto
        }

        // Aplicar estilo a las etiquetas de texto del eje X
        for (Node node : chart.lookupAll(".axis-label")) {
            if (node instanceof Label) {
                ((Label) node).setStyle("-fx-font-weight: bold;");
            }
        }

        // Aplicar estilo específico a las etiquetas de categoría (nombres de algoritmos)
        for (Node node : chart.lookupAll(".chart-horizontal-grid-lines")) {
            // No hacer nada con las líneas de grid
        }

        // La forma más efectiva: aplicar CSS directamente al eje categoría
        chart.lookup(".axis").setStyle("-fx-tick-label-font-weight: bold;");

        // Alternativa: buscar específicamente las etiquetas de texto
        for (Node node : chart.lookupAll(".text")) {
            node.setStyle("-fx-font-weight: bold;");
        }
    }
}