
package controller;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import app.Navegacao;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import model.ItemPedido;
import model.Pedido;
import service.PedidoService;

public class UbiChefController {

    // ===== Componentes que vêm do UbiChef.fxml =====

    @FXML
    private VBox colunaPendentes;

    @FXML
    private VBox colunaEmPreparo;

    @FXML
    private VBox colunaProntos;

    @FXML
    private Label tituloPendentes;

    @FXML
    private Label tituloEmPreparo;

    @FXML
    private Label tituloProntos;

    @FXML
    private Label labelResumo;

    @FXML
    private Label labelUltimaAtualizacao;

    // ===== Variáveis da tela =====

    private final PedidoService pedidoService = new PedidoService();

    // "Relógio" que chama carregarPedidos() de tempos em tempos
    private Timeline atualizacaoAutomatica;

    @FXML
    public void initialize() {

        carregarPedidos();

        // A cada 5 segundos, busca os pedidos de novo no banco.
        // Assim, um pedido feito no Atendimento aparece aqui sozinho.
        atualizacaoAutomatica = new Timeline(
            new KeyFrame(Duration.seconds(5), evento -> carregarPedidos())
        );

        atualizacaoAutomatica.setCycleCount(Timeline.INDEFINITE); // repete para sempre

        atualizacaoAutomatica.play();
    }

    // Busca os pedidos de cada status e preenche as três colunas
    @FXML
    public void carregarPedidos() {

        try {

            List<Pedido> pendentes = pedidoService.listarPorStatus("PENDENTE");
            List<Pedido> emPreparo = pedidoService.listarPorStatus("EM_PREPARO");
            List<Pedido> prontos = pedidoService.listarPorStatus("PRONTO");

            preencherColuna(colunaPendentes, pendentes);
            preencherColuna(colunaEmPreparo, emPreparo);
            preencherColuna(colunaProntos, prontos);

            tituloPendentes.setText("☰  Pendentes (" + pendentes.size() + ")");
            tituloEmPreparo.setText("♨  Em preparo (" + emPreparo.size() + ")");
            tituloProntos.setText("✓  Prontos (" + prontos.size() + ")");

            labelResumo.setText(
                pendentes.size() + " Pendentes  •  "
                + emPreparo.size() + " Em preparo  •  "
                + prontos.size() + " Prontos"
            );

            String hora = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")
            );

            labelUltimaAtualizacao.setText(
                "A tela busca os pedidos a cada 5 segundos. Última atualização: "
                + hora
            );

        } catch (SQLException erro) {

            // Não abre janela de erro aqui, senão apareceria uma a cada 5 s
            labelUltimaAtualizacao.setText(
                "Sem conexão com o banco. Tentando de novo em 5 segundos..."
            );

            erro.printStackTrace();
        }
    }

    // Limpa a coluna e coloca um cartão para cada pedido
    private void preencherColuna(VBox coluna, List<Pedido> pedidos) {

        coluna.getChildren().clear();

        if (pedidos.isEmpty()) {

            Label vazio = new Label("Nenhum pedido aqui.");

            vazio.setStyle("-fx-font-size: 14px; -fx-text-fill: #999999;");

            coluna.getChildren().add(vazio);

            return;
        }

        for (Pedido pedido : pedidos) {
            coluna.getChildren().add(criarCartaoPedido(pedido));
        }
    }

    // Monta o cartão de um pedido: número, cliente, itens, observação e botão
    private VBox criarCartaoPedido(Pedido pedido) {

        // A cor e o texto do botão dependem do status do pedido
        String cor;
        String corTextoBotao;
        String textoBotao;

        switch (pedido.getStatus()) {

            case "PENDENTE":
                cor = "#E63946";
                corTextoBotao = "white";
                textoBotao = "▶  Iniciar preparo";
                break;

            case "EM_PREPARO":
                cor = "#F4B400";
                corTextoBotao = "#242328";
                textoBotao = "✓  Marcar como pronto";
                break;

            default: // PRONTO
                cor = "#168B50";
                corTextoBotao = "white";
                textoBotao = "✓  Entregue no balcão";
                break;
        }

        VBox cartao = new VBox(8);

        cartao.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: #EAE7E4;"
            + "-fx-border-radius: 14;"
            + "-fx-padding: 14;"
        );

        // Número do pedido: 25 vira "#025"
        Label numero = new Label("#" + String.format("%03d", pedido.getId()));

        numero.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + cor + ";"
        );

        // Cliente
        Label cliente = new Label(pedido.getNomeCliente() + " • Balcão");

        cliente.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #242328;"
        );

        cartao.getChildren().addAll(numero, cliente, new Separator());

        // Itens: "2 × UbiBurger"
        for (ItemPedido item : pedido.getItens()) {

            Label linhaItem = new Label(
                item.getQuantidade() + " × " + item.getNomeProduto()
            );

            linhaItem.setStyle("-fx-font-size: 15px; -fx-text-fill: #242328;");

            cartao.getChildren().add(linhaItem);
        }

        // Observação (caixa rosa)
        String textoObservacao = pedido.getObservacao() == null
                ? "Sem observações"
                : pedido.getObservacao();

        Label observacao = new Label("Obs.: " + textoObservacao);

        observacao.setWrapText(true);
        observacao.setMaxWidth(Double.MAX_VALUE);

        observacao.setStyle(
            "-fx-background-color: #FDEEEE; -fx-text-fill: #C62828;"
            + "-fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 8;"
        );

        // Botão que avança o status
        Button botao = new Button(textoBotao);

        botao.setMaxWidth(Double.MAX_VALUE);

        botao.setStyle(
            "-fx-background-color: " + cor + ";"
            + "-fx-text-fill: " + corTextoBotao + ";"
            + "-fx-font-size: 15px; -fx-font-weight: bold;"
            + "-fx-background-radius: 10; -fx-padding: 10; -fx-cursor: hand;"
        );

        botao.setOnAction(evento -> avancarPedido(pedido));

        cartao.getChildren().addAll(observacao, botao);

        return cartao;
    }

    // Muda o pedido para o próximo status e atualiza a tela
    private void avancarPedido(Pedido pedido) {

        try {

            pedidoService.avancarStatus(pedido);

            carregarPedidos();

        } catch (IllegalArgumentException | SQLException erro) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Erro ao mudar status");
            alerta.setHeaderText(null);
            alerta.setContentText(erro.getMessage());

            alerta.showAndWait();
        }
    }

    // Volta para o Atendimento (e desliga o "relógio" desta tela)
    @FXML
    public void voltarAtendimento() {

        atualizacaoAutomatica.stop();

        Navegacao.abrirTela(
            colunaPendentes,
            "src/view/Atendimento.fxml",
            "UbiDarpio - Atendimento"
        );
    }
}
