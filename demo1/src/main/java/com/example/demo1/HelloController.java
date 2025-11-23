package com.example.demo1;

import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URISyntaxException;

public class HelloController {

    @FXML
    private Label welcomeText;
    @FXML
    private Button btnAdd;
    @FXML
    private Button btnDelete;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnSearch;
    @FXML
    private TextField txtSearch;
    @FXML
    private Label labelCount;

    private Stage editDialogStage;
    private EditController editController;

    @FXML
    private TableView<Person> tableAddressBook;
    @FXML
    private TableColumn<Person, String> columnPIP;
    @FXML
    private TableColumn<Person, String> columnPHONE;

    private CollectionAddressBook addressBookImpl = new CollectionAddressBook();

    @FXML
    public void initialize() {
        columnPIP.setCellValueFactory(new PropertyValueFactory<>("PIP"));
        columnPHONE.setCellValueFactory(new PropertyValueFactory<>("PHONE"));

        addressBookImpl.getPersonList().addListener(new ListChangeListener<Person>() {
            @Override
            public void onChanged(Change<? extends Person> change) {
                updateCountLabel();
            }
        });

        addressBookImpl.fillTestData();
        tableAddressBook.setItems(addressBookImpl.getPersonList());
        updateCountLabel();
    }

    private void updateCountLabel() {
        labelCount.setText("Кількість записів: " + addressBookImpl.getPersonList().size());
    }

    @FXML
    void openNewWindow(ActionEvent event) throws IOException, URISyntaxException {
        Button clickedButton = (Button) event.getSource();

        switch (clickedButton.getId()) {
            case "btnAdd":
                showEditWindow(null);
                break;
            case "btnEdit":
                Person selected = tableAddressBook.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showEditWindow(selected);
                    tableAddressBook.refresh();
                }
                break;
            case "btnDelete":
                deleteRecord();
                break;
        }
    }

    private void showEditWindow(Person person) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("edit.fxml"));
            Parent fxmlEdit = fxmlLoader.load();
            editController = fxmlLoader.getController();

            if (person != null) {
                editController.setPerson(person);
            } else {
                editController.setPerson(new Person());
            }

            editDialogStage = new Stage();
            editDialogStage.setTitle("Редагування");
            editDialogStage.setScene(new Scene(fxmlEdit, 600, 200));
            editDialogStage.initModality(Modality.WINDOW_MODAL);
            editDialogStage.initOwner(btnAdd.getScene().getWindow());
            editDialogStage.showAndWait();

            if (person == null) {
                addressBookImpl.add(editController.getPerson());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void deleteRecord() {
        Person selected = tableAddressBook.getSelectionModel().getSelectedItem();
        if (selected != null) {
            addressBookImpl.delete(selected);
            new_Alert(null);
        }
    }


    @FXML
    void new_Alert(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Видалення");
        alert.setHeaderText("Результат:");
        alert.setContentText("Ви успішно видалили запис!");
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("my.css").toExternalForm());
        alert.showAndWait();
    }

    @FXML
    void openNewWindowOtherLabs() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("other.labs.fxml"));
            Parent root = fxmlLoader.load();

            Stage stage = new Stage();
            stage.setTitle("Other Labs");
            stage.setScene(new Scene(root, 600, 400));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(btnSearch.getScene().getWindow());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
