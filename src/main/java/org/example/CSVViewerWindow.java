package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.List;

public class CSVViewerWindow extends Stage {

    public CSVViewerWindow(CSVColumnar csvData) {
        setTitle("Datos CSV Completos - Weather History");
        setWidth(1200);
        setHeight(700);

        TableView<ObservableList<String>> table = createTable(csvData);
        BorderPane root = new BorderPane(table);
        Scene scene = new Scene(root);
        setScene(scene);
    }

    private TableView<ObservableList<String>> createTable(CSVColumnar csvData) {
        TableView<ObservableList<String>> table = new TableView<>();

        List<String> headers = csvData.getHeaders();
        List<String[]> rows = csvData.getRows();

        // Crear columnas dinámicamente para TODOS los headers
        for (int i = 0; i < headers.size(); i++) {
            final int columnIndex = i;
            TableColumn<ObservableList<String>, String> column = new TableColumn<>(headers.get(i));
            column.setCellValueFactory(cellData -> {
                ObservableList<String> row = cellData.getValue();
                return new javafx.beans.property.SimpleStringProperty(
                        columnIndex < row.size() ? row.get(columnIndex) : ""
                );
            });
            column.setPrefWidth(150);
            table.getColumns().add(column);
        }

        // Llenar datos
        ObservableList<ObservableList<String>> data = FXCollections.observableArrayList();
        for (String[] rowArray : rows) {
            ObservableList<String> row = FXCollections.observableArrayList(rowArray);
            data.add(row);
        }

        table.setItems(data);
        return table;
    }
}