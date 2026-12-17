package interpreter.view.gui;

import interpreter.view.Examples;
import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.statement.IStatement;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;

public class SelectProgramController {
    @FXML private ListView<IStatement> programs;
    @FXML private Button runButton;

    @FXML
    private void initialize() {
        programs.getItems().setAll(Examples.all());
        runButton.disableProperty().bind(
                programs.getSelectionModel().selectedItemProperty().isNull());
        programs.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && !programs.getSelectionModel().isEmpty()) {
                handleRun();
            }
        });
    }

    @FXML
    private void handleRun() {
        IStatement program = programs.getSelectionModel().getSelectedItem();
        int number = programs.getSelectionModel().getSelectedIndex() + 1;
        try {
            program.typecheck(new MyDictionary<>());
            // Placeholder until Step 4 wires in program-view.fxml
            new Alert(Alert.AlertType.INFORMATION,
                    "Example " + number + " passed type checking.").showAndWait();
        } catch (MyException e) {
            new Alert(Alert.AlertType.ERROR,
                    "The program is not well typed:\n" + e.getMessage()).showAndWait();
        }
    }
}