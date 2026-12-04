package Modelo;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Menú principal de la aplicación.
 *
 * Es una capa exclusivamente visual: no modifica el estado del juego ni las
 * reglas del dominio. "Jugar / Continuar" abre la vista de tienda que ya
 * existía como pantalla inicial y "Salir" cierra la aplicación.
 */
public class MenuController {

    @FXML
    public void jugar(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Balatro.view.tienda.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    public void salir() {
        Platform.exit();
    }
}
