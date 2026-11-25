
package app;

import java.io.File;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

// Troca a tela que aparece na janela.
// Faz o mesmo que o LoginController já fazia, mas num lugar só,
// para não repetir esse código em todas as telas.
public class Navegacao {

    // elementoDaTela: qualquer botão/campo da tela atual (serve para achar a janela)
    // caminhoFxml: ex. "src/view/Atendimento.fxml"
    public static void abrirTela(Node elementoDaTela,
                                 String caminhoFxml,
                                 String titulo) {

        try {

            File arquivo = new File(caminhoFxml);

            Parent tela = FXMLLoader.load(arquivo.toURI().toURL());

            Scene cena = new Scene(tela);

            Stage janela = (Stage) elementoDaTela.getScene().getWindow();

            janela.setTitle(titulo);
            janela.setScene(cena);
            janela.centerOnScreen();

        } catch (Exception erro) {

            erro.printStackTrace();

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Erro ao abrir tela");
            alerta.setHeaderText(null);
            alerta.setContentText(
                "Não foi possível abrir " + caminhoFxml + "\n\n" + erro
            );

            alerta.showAndWait();
        }
    }
}
