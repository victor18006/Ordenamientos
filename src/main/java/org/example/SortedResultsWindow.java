package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.Map;

public class SortedResultsWindow extends Stage {

    @SuppressWarnings("unchecked")
    public SortedResultsWindow(Map<String, Double[]> sortedResults) {
        setTitle("Resultados Ordenados por Algoritmo");
        setWidth(500);
        setHeight(600);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // ComboBox para seleccionar algoritmo
        HBox topPanel = new HBox(10);
        topPanel.setPadding(new Insets(0, 0, 10, 0));

        Label label = new Label("Seleccionar algoritmo:");
        ComboBox<String> algoComboBox = new ComboBox<>();
        algoComboBox.getItems().addAll(sortedResults.keySet());
        if (!sortedResults.isEmpty()) {
            algoComboBox.setValue(sortedResults.keySet().iterator().next());
        }

        topPanel.getChildren().addAll(label, algoComboBox);
        root.setTop(topPanel);

        // Tabla para mostrar resultados
        TableView<SortedValue> table = new TableView<>();

        TableColumn<SortedValue, Integer> indexCol = new TableColumn<>("Índice");
        indexCol.setCellValueFactory(new PropertyValueFactory<>("index"));
        indexCol.setPrefWidth(80);

        TableColumn<SortedValue, Double> valueCol = new TableColumn<>("Valor");
        valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueCol.setPrefWidth(150);

        table.getColumns().addAll(indexCol, valueCol);
        root.setCenter(table);

        // Actualizar tabla cuando cambie la selección
        algoComboBox.setOnAction(e -> {
            String selectedAlgo = algoComboBox.getValue();
            if (selectedAlgo != null && sortedResults.containsKey(selectedAlgo)) {
                updateTable(table, sortedResults.get(selectedAlgo), selectedAlgo);
            }
        });

        // Mostrar datos iniciales
        if (!sortedResults.isEmpty() && algoComboBox.getValue() != null) {
            updateTable(table, sortedResults.get(algoComboBox.getValue()), algoComboBox.getValue());
        }

        Scene scene = new Scene(root);
        setScene(scene);
    }

    private void updateTable(TableView<SortedValue> table, Double[] data, String algorithm) {
        ObservableList<SortedValue> tableData = FXCollections.observableArrayList();

        if (data != null) {
            // Mostrar solo los primeros 1000 elementos para no sobrecargar la UI
            int displayCount = Math.min(data.length, 1000);
            for (int i = 0; i < displayCount; i++) {
                tableData.add(new SortedValue(i, data[i]));
            }

            table.setItems(tableData);
            setTitle("Resultados Ordenados - " + algorithm + " (mostrando " + displayCount + " de " + data.length + " elementos)");
        }
    }

    // Clase para mostrar valores ordenados
    public static class SortedValue {
        private final int index;
        private final double value;

        public SortedValue(int index, double value) {
            this.index = index;
            this.value = value;
        }

        public int getIndex() { return index; }
        public double getValue() { return value; }
    }
}