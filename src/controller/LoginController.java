
package controller;

import java.io.File;
import java.sql.SQLException;

import app.Sessao;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Usuario;
import service.AuthService;

public class LoginController {

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private Label mensagem;

    private final AuthService authService = new AuthService();

    @FXML
    public void entrar() {

        try {

            Usuario usuario = authService.autenticar(
                campoEmail.getText(),
                campoSenha.getText()
            );

            if (usuario == null) {
                mensagem.setText("E-mail ou senha inválidos.");
                return;
            }

            // Guarda o usuário logado (o Atendimento usa o id dele no pedido)
            Sessao.setUsuarioLogado(usuario);

            File arquivo = new File("src/view/Produtos.fxml");

            Parent tela = FXMLLoader.load(arquivo.toURI().toURL());

            Scene cena = new Scene(tela);

            Stage janela = (Stage) campoEmail.getScene().getWindow();

            janela.setTitle("UbiDarpio - Gerenciamento de Produtos");
            janela.setScene(cena);
            janela.centerOnScreen();

        } catch (IllegalArgumentException erro) {

            mensagem.setText(erro.getMessage());

        } catch (SQLException erro) {

            mensagem.setText("Erro ao acessar o banco de dados.");
            erro.printStackTrace();

        } catch (Exception erro) {

            erro.printStackTrace();

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Erro ao abrir produtos");
            alerta.setHeaderText("Não foi possível carregar a tela principal.");

            alerta.setContentText(
                erro.toString() +
                (erro.getCause() != null
                    ? "\n\nCausa: " + erro.getCause()
                    : "")
            );

            alerta.getDialogPane().setPrefWidth(650);
            alerta.showAndWait();
        }
    }
}
