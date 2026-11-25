
package controller;

import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.Navegacao;
import app.Sessao;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.ItemPedido;
import model.Pedido;
import model.Produto;
import model.Usuario;
import service.PedidoService;
import service.ProdutoService;

public class AtendimentoController {

    // ===== Componentes que vêm do Atendimento.fxml (mesmo nome do fx:id) =====

    @FXML
    private TextField campoPesquisa;

    @FXML
    private FlowPane gradeProdutos;

    @FXML
    private TextField campoCliente;

    @FXML
    private VBox listaItens;

    @FXML
    private TextArea campoObservacao;

    @FXML
    private Label labelTotal;

    @FXML
    private Button botaoPix;

    @FXML
    private Button botaoCartao;

    @FXML
    private Button botaoDinheiro;

    @FXML
    private Button botaoSair;

    // ===== Variáveis da tela =====

    private final ProdutoService produtoService = new ProdutoService();

    private final PedidoService pedidoService = new PedidoService();

    // Produtos que aparecem no catálogo
    private final List<Produto> produtos = new ArrayList<>();

    // Itens que o atendente já colocou no pedido (o "carrinho")
    private final List<ItemPedido> carrinho = new ArrayList<>();

    // PIX, CARTAO ou DINHEIRO (null = ainda não escolheu)
    private String formaPagamento = null;

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    // O JavaFX chama este método sozinho quando a tela abre
    @FXML
    public void initialize() {

        // Toda vez que o texto da busca muda, redesenha o catálogo
        campoPesquisa.textProperty().addListener(
            (observacao, valorAntigo, valorNovo) -> mostrarCatalogo()
        );

        pintarBotoesPagamento();

        carregarProdutos();

        atualizarCarrinho();
    }

    // ===================== CATÁLOGO =====================

    // Busca os produtos no banco e guarda só os ativos
    private void carregarProdutos() {

        try {

            produtos.clear();

            for (Produto produto : produtoService.listarTodos()) {

                if (produto.isAtivo()) {
                    produtos.add(produto);
                }
            }

            mostrarCatalogo();

        } catch (SQLException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro ao carregar produtos",
                "Não foi possível consultar os produtos no banco de dados."
            );

            erro.printStackTrace();
        }
    }

    // Desenha um cartão para cada produto que combina com a busca
    private void mostrarCatalogo() {

        gradeProdutos.getChildren().clear();

        String pesquisa = campoPesquisa.getText() == null
                ? ""
                : campoPesquisa.getText().trim().toLowerCase();

        for (Produto produto : produtos) {

            String nome = produto.getNome() == null
                    ? ""
                    : produto.getNome().toLowerCase();

            if (nome.contains(pesquisa)) {
                gradeProdutos.getChildren().add(criarCartaoProduto(produto));
            }
        }

        if (gradeProdutos.getChildren().isEmpty()) {

            Label aviso = new Label("Nenhum produto encontrado.");

            aviso.setStyle(
                "-fx-font-size: 16px; -fx-text-fill: #85838B; -fx-padding: 20;"
            );

            gradeProdutos.getChildren().add(aviso);
        }
    }

    // Monta o cartão: foto, nome, estoque, preço e botão "+"
    private VBox criarCartaoProduto(Produto produto) {

        VBox cartao = new VBox(6);

        cartao.setPrefWidth(190);
        cartao.setMaxWidth(190);

        cartao.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 16;"
            + "-fx-border-color: #EAE7E4;"
            + "-fx-border-radius: 16;"
            + "-fx-padding: 0 0 12 0;"
        );

        // Foto (ou um quadro cinza se não tiver foto)
        cartao.getChildren().add(criarImagem(produto));

        // Nome
        Label nome = new Label(produto.getNome());

        nome.setWrapText(true);

        nome.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold;"
            + "-fx-text-fill: #242328; -fx-padding: 0 12;"
        );

        // Disponibilidade
        Label estoque = new Label(
            "Disponível • Estoque: " + produto.getEstoque()
        );

        estoque.setStyle(
            "-fx-font-size: 11px; -fx-text-fill: #888888; -fx-padding: 0 12;"
        );

        // Linha de baixo: preço + botão "+"
        Label preco = new Label(formatoMoeda.format(produto.getPreco()));

        preco.setStyle(
            "-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #E63946;"
        );

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Button botaoAdicionar = new Button("+");

        botaoAdicionar.setStyle(
            "-fx-background-color: #E63946; -fx-text-fill: white;"
            + "-fx-font-size: 16px; -fx-font-weight: bold;"
            + "-fx-background-radius: 10; -fx-cursor: hand;"
            + "-fx-padding: 4 14;"
        );

        // Quando clicar no "+", coloca o produto no carrinho
        botaoAdicionar.setOnAction(evento -> adicionarAoCarrinho(produto));

        HBox linhaPreco = new HBox(preco, espaco, botaoAdicionar);

        linhaPreco.setAlignment(Pos.CENTER_LEFT);
        linhaPreco.setStyle("-fx-padding: 0 12;");

        cartao.getChildren().addAll(nome, estoque, linhaPreco);

        return cartao;
    }

    // Procura a foto do produto. Se não achar, usa a foto padrão da categoria.
    private Region criarImagem(Produto produto) {

        File arquivoImagem = null;

        // 1. Foto escolhida no cadastro do produto
        if (produto.getImagem() != null && !produto.getImagem().isBlank()) {
            arquivoImagem = new File(produto.getImagem());
        }

        // 2. Foto padrão da pasta da categoria
        if (arquivoImagem == null || !arquivoImagem.exists()) {
            arquivoImagem = new File(
                "imagens/produtos/" + pastaDaCategoria(produto.getCategoria())
                + "/padrao.jpg"
            );
        }

        VBox moldura = new VBox();

        moldura.setPrefSize(190, 110);
        moldura.setMinHeight(110);
        moldura.setAlignment(Pos.CENTER);

        if (arquivoImagem.exists()) {

            Image imagem = new Image(
                arquivoImagem.toURI().toString(),
                190, 110, false, true, true
            );

            moldura.getChildren().add(new ImageView(imagem));

        } else {

            moldura.setStyle(
                "-fx-background-color: #F1EFEC; -fx-background-radius: 16 16 0 0;"
            );

            moldura.getChildren().add(new Label("Sem foto"));
        }

        return moldura;
    }

    // "Hambúrgueres" -> "hamburgueres" (nome da pasta dentro de imagens/produtos)
    private String pastaDaCategoria(String categoria) {

        if (categoria == null) {
            return "";
        }

        switch (categoria) {

            case "Hambúrgueres":
                return "hamburgueres";

            case "Acompanhamentos":
                return "acompanhamentos";

            case "Bebidas":
                return "bebidas";

            default:
                return "";
        }
    }

    // ===================== CARRINHO =====================

    // Coloca 1 unidade do produto no pedido
    private void adicionarAoCarrinho(Produto produto) {

        // Se o produto já está no carrinho, só aumenta a quantidade
        for (ItemPedido item : carrinho) {

            if (item.getProdutoId() == produto.getId()) {

                item.setQuantidade(item.getQuantidade() + 1);

                atualizarCarrinho();

                return;
            }
        }

        // Se não está, cria um item novo
        ItemPedido novoItem = new ItemPedido();

        novoItem.setProdutoId(produto.getId());
        novoItem.setNomeProduto(produto.getNome());
        novoItem.setQuantidade(1);
        novoItem.setPrecoUnitario(produto.getPreco()); // preço que veio do banco

        carrinho.add(novoItem);

        atualizarCarrinho();
    }

    // Tira 1 unidade. Se chegar a zero, o item sai do pedido.
    private void removerDoCarrinho(ItemPedido item) {

        item.setQuantidade(item.getQuantidade() - 1);

        if (item.getQuantidade() <= 0) {
            carrinho.remove(item);
        }

        atualizarCarrinho();
    }

    // Redesenha a lista de itens e recalcula o total
    private void atualizarCarrinho() {

        listaItens.getChildren().clear();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : carrinho) {

            listaItens.getChildren().add(criarLinhaItem(item));

            total = total.add(item.calcularSubtotal());
        }

        if (carrinho.isEmpty()) {

            Label vazio = new Label("Nenhum item. Clique no + de um produto.");

            vazio.setStyle("-fx-font-size: 13px; -fx-text-fill: #999999;");

            listaItens.getChildren().add(vazio);
        }

        labelTotal.setText(formatoMoeda.format(total));
    }

    // Uma linha do tipo:  [−]  2 × UbiBurger ........ R$ 65,80
    private HBox criarLinhaItem(ItemPedido item) {

        Button botaoMenos = new Button("−");

        botaoMenos.setStyle(
            "-fx-background-color: #EEEEEC; -fx-text-fill: #242328;"
            + "-fx-font-weight: bold; -fx-background-radius: 8;"
            + "-fx-padding: 2 9; -fx-cursor: hand;"
        );

        botaoMenos.setOnAction(evento -> removerDoCarrinho(item));

        Label descricao = new Label(
            item.getQuantidade() + " × " + item.getNomeProduto()
        );

        descricao.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #242328;"
        );

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Label subtotal = new Label(
            formatoMoeda.format(item.calcularSubtotal())
        );

        subtotal.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #242328;"
        );

        HBox linha = new HBox(8, botaoMenos, descricao, espaco, subtotal);

        linha.setAlignment(Pos.CENTER_LEFT);

        linha.setStyle(
            "-fx-border-color: #EEEEEE; -fx-border-width: 0 0 1 0;"
            + "-fx-padding: 5 0;"
        );

        return linha;
    }

    // ===================== PAGAMENTO =====================

    @FXML
    public void escolherPix() {
        formaPagamento = "PIX";
        pintarBotoesPagamento();
    }

    @FXML
    public void escolherCartao() {
        formaPagamento = "CARTAO";
        pintarBotoesPagamento();
    }

    @FXML
    public void escolherDinheiro() {
        formaPagamento = "DINHEIRO";
        pintarBotoesPagamento();
    }

    // O botão escolhido fica vermelho; os outros, cinza
    private void pintarBotoesPagamento() {

        String estiloAtivo =
            "-fx-background-color: #E63946; -fx-text-fill: white;"
            + "-fx-font-size: 14px; -fx-font-weight: bold;"
            + "-fx-background-radius: 25; -fx-padding: 9 18; -fx-cursor: hand;";

        String estiloInativo =
            "-fx-background-color: #EEEEEC; -fx-text-fill: #242328;"
            + "-fx-font-size: 14px; -fx-font-weight: bold;"
            + "-fx-background-radius: 25; -fx-padding: 9 18; -fx-cursor: hand;";

        botaoPix.setStyle(
            "PIX".equals(formaPagamento) ? estiloAtivo : estiloInativo
        );

        botaoCartao.setStyle(
            "CARTAO".equals(formaPagamento) ? estiloAtivo : estiloInativo
        );

        botaoDinheiro.setStyle(
            "DINHEIRO".equals(formaPagamento) ? estiloAtivo : estiloInativo
        );
    }

    // ===================== CONFIRMAR PEDIDO =====================

    @FXML
    public void confirmarPedido() {

        Usuario usuario = Sessao.getUsuarioLogado();

        if (usuario == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Sessão expirada",
                "Faça login novamente para registrar pedidos."
            );

            return;
        }

        // Monta o objeto Pedido com o que foi digitado na tela
        Pedido pedido = new Pedido();

        pedido.setUsuarioId(usuario.getId());
        pedido.setNomeCliente(campoCliente.getText());
        pedido.setObservacao(campoObservacao.getText());
        pedido.setFormaPagamento(formaPagamento);

        try {

            // O service valida, calcula o total e salva tudo no banco
            int numeroPedido = pedidoService.cadastrar(pedido, carrinho);

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Pedido enviado para a cozinha!",
                "Pedido #" + String.format("%03d", numeroPedido)
                + " registrado.\nTotal: "
                + formatoMoeda.format(pedido.getValorTotal())
            );

            limparPedido();

        } catch (IllegalArgumentException erro) {

            // Erros de validação (sem itens, sem forma de pagamento...)
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Confira o pedido",
                erro.getMessage()
            );

        } catch (SQLException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro no banco de dados",
                erro.getMessage()
            );

            erro.printStackTrace();
        }
    }

    // Deixa a tela pronta para o próximo cliente
    @FXML
    public void limparPedido() {

        carrinho.clear();

        campoCliente.clear();

        campoObservacao.clear();

        formaPagamento = null;

        pintarBotoesPagamento();

        atualizarCarrinho();
    }

    // ===================== NAVEGAÇÃO =====================

    @FXML
    public void abrirProdutos() {
        Navegacao.abrirTela(
            gradeProdutos,
            "src/view/Produtos.fxml",
            "UbiDarpio - Gerenciamento de Produtos"
        );
    }

    @FXML
    public void abrirUbiChef() {
        Navegacao.abrirTela(
            gradeProdutos,
            "src/view/UbiChef.fxml",
            "UbiChef - Cozinha"
        );
    }

    @FXML
    public void sair() {

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Sair do sistema");
        confirmacao.setHeaderText(null);
        confirmacao.setContentText("Deseja realmente encerrar sua sessão?");

        if (confirmacao.showAndWait().orElse(null) != ButtonType.OK) {
            return;
        }

        Sessao.setUsuarioLogado(null);

        Navegacao.abrirTela(botaoSair, "src/view/Login.fxml", "UbiDarpio - Login");
    }

    // Mostra uma janelinha de mensagem
    private void mostrarAlerta(Alert.AlertType tipo,
                               String titulo,
                               String mensagem) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
