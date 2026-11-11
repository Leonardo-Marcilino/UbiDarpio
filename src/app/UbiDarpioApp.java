
package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;

public class UbiDarpioApp extends Application {

    @Override
    public void start(Stage janela) throws Exception {

        File arquivo = new File("src/view/Login.fxml");

        Parent tela = FXMLLoader.load(arquivo.toURI().toURL());

        Scene cena = new Scene(tela);

        janela.setTitle("UbiDarpio - Login");
        janela.setScene(cena);
        janela.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

//mvn clean javafx:run - para aparecer o javafx
