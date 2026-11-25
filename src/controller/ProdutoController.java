
package controller;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import app.Navegacao;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Produto;
import service.ImagemProdutoService;
import service.ProdutoService;

public class ProdutoController {

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoDescricao;

    @FXML
    private ComboBox<String> campoCategoria;

    @FXML
    private TextField campoPreco;

    @FXML
    private TextField campoEstoque;

    @FXML
    private Button botaoSalvar;

    @FXML
    private Button botaoSair;

    @FXML
    private TextField campoPesquisa;

    @FXML
    private VBox listaProdutos;

    @FXML
    private Button botaoTodos;

    @FXML
    private Button botaoHamburgueres;

    @FXML
    private Button botaoAcompanhamentos;

    @FXML
    private Button botaoBebidas;

    @FXML
    private Label tituloFormulario;

    @FXML
    private Button botaoSelecionarImagem;

    @FXML
    private Label labelImagemSelecionada;

    private final ProdutoService produtoService = new ProdutoService();

    private final ImagemProdutoService imagemProdutoService =
            new ImagemProdutoService();

    private final List<Produto> produtosCarregados = new ArrayList<>();

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private String filtroCategoria = "Todos";

    private int produtoEmEdicaoId = 0;

    private String caminhoImagemSelecionada = null;

    private final Path pastaImagens =
            Paths.get("imagens", "produtos");

    @FXML
    public void initialize() {

        campoCategoria.getItems().addAll(
            "Hambúrgueres",
            "Acompanhamentos",
            "Bebidas"
        );

        botaoSalvar.setOnAction(event -> salvarProduto());

        botaoSair.setOnAction(event -> sair());

        botaoSelecionarImagem.setOnAction(
            event -> selecionarImagem()
        );

        botaoTodos.setOnAction(event -> aplicarFiltro("Todos"));

        botaoHamburgueres.setOnAction(
            event -> aplicarFiltro("Hambúrgueres")
        );

        botaoAcompanhamentos.setOnAction(
            event -> aplicarFiltro("Acompanhamentos")
        );

        botaoBebidas.setOnAction(
            event -> aplicarFiltro("Bebidas")
        );

        campoPesquisa.textProperty().addListener(
            (observacao, valorAntigo, valorNovo) -> atualizarLista()
        );

        carregarProdutos();

        limparCampos();
    }

    // Seleciona uma imagem no computador
    private void selecionarImagem() {

        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar imagem do produto");

        seletor.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter(
                "Imagens",
                "*.png",
                "*.jpg",
                "*.jpeg"
            )
        );

        Stage janela = (Stage) botaoSelecionarImagem
                .getScene().getWindow();

        File arquivoSelecionado = seletor.showOpenDialog(janela);

        if (arquivoSelecionado == null) {
            return;
        }

        try {

            Files.createDirectories(pastaImagens);

            String nomeOriginal = arquivoSelecionado.getName();

            String extensao = "";

            int ponto = nomeOriginal.lastIndexOf(".");

            if (ponto >= 0) {
                extensao = nomeOriginal.substring(ponto).toLowerCase();
            }

            String nomeNovo = UUID.randomUUID() + extensao;

            Path destino = pastaImagens.resolve(nomeNovo);

            Files.copy(
                arquivoSelecionado.toPath(),
                destino,
                StandardCopyOption.REPLACE_EXISTING
            );

            caminhoImagemSelecionada = destino.toString();

            labelImagemSelecionada.setText(
                "Imagem selecionada: " + nomeOriginal
            );

        } catch (IOException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro ao selecionar imagem",
                "Não foi possível copiar a imagem para o projeto."
            );

            erro.printStackTrace();
        }
    }

    // Prepara o formulário para cadastrar um novo produto
    @FXML
    public void novoProduto() {

        limparCampos();

        campoNome.requestFocus();
    }

    // Busca os produtos no banco de dados
    private void carregarProdutos() {

        try {

            produtosCarregados.clear();

            produtosCarregados.addAll(produtoService.listarTodos());

            atualizarLista();

        } catch (SQLException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro ao carregar produtos",
                "Não foi possível consultar os produtos no banco de dados."
            );

            erro.printStackTrace();
        }
    }

    // Atualiza a listagem conforme pesquisa e categoria
    private void atualizarLista() {

        listaProdutos.getChildren().clear();

        String pesquisa = campoPesquisa.getText() == null
                ? ""
                : campoPesquisa.getText().trim().toLowerCase();

        int quantidadeEncontrada = 0;

        for (Produto produto : produtosCarregados) {

            String nomeProduto = produto.getNome() == null
                    ? ""
                    : produto.getNome();

            String categoriaProduto = produto.getCategoria() == null
                    ? ""
                    : produto.getCategoria();

            String descricaoProduto = produto.getDescricao() == null
                    ? ""
                    : produto.getDescricao();

            boolean correspondeCategoria =
                    filtroCategoria.equals("Todos")
                    || categoriaProduto.equalsIgnoreCase(filtroCategoria);

            boolean correspondePesquisa =
                    nomeProduto.toLowerCase().contains(pesquisa)
                    || categoriaProduto.toLowerCase().contains(pesquisa)
                    || descricaoProduto.toLowerCase().contains(pesquisa);

            if (correspondeCategoria && correspondePesquisa) {

                listaProdutos.getChildren().add(
                    criarLinhaProduto(produto)
                );

                quantidadeEncontrada++;
            }
        }

        if (quantidadeEncontrada == 0) {

            Label mensagem = new Label("Nenhum produto encontrado.");

            mensagem.setStyle(
                "-fx-font-size: 16px; -fx-text-fill: #85838B; -fx-padding: 20;"
            );

            listaProdutos.getChildren().add(mensagem);
        }
    }

    // Cria a linha visual de cada produto
    private GridPane criarLinhaProduto(Produto produto) {

        GridPane linha = new GridPane();

        linha.setAlignment(Pos.CENTER_LEFT);
        linha.setHgap(10);
        linha.setPadding(new Insets(17, 12, 17, 12));

        linha.setMinWidth(760);
        linha.setPrefWidth(760);
        linha.setMaxWidth(760);

        linha.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: #EAE7E4;"
            + "-fx-border-radius: 14;"
        );

        double[] larguras = {
            80, 125, 140, 75, 65, 95, 90
        };

        for (double largura : larguras) {

            ColumnConstraints coluna =
                    new ColumnConstraints(largura, largura, largura);

            linha.getColumnConstraints().add(coluna);
        }

        // Imagem do produto
        VBox areaImagem = new VBox();

        areaImagem.setMinWidth(80);
        areaImagem.setPrefWidth(80);
        areaImagem.setAlignment(Pos.CENTER);

        Path caminhoImagem = localizarImagemProduto(produto);

        boolean imagemCarregada = false;

        if (caminhoImagem != null && Files.exists(caminhoImagem)) {

            try {

                Image imagem = new Image(
                    caminhoImagem.toUri().toString(),
                    68,
                    60,
                    true,
                    true,
                    true
                );

                if (!imagem.isError()) {

                    ImageView visualizacao = new ImageView(imagem);

                    visualizacao.setFitWidth(68);
                    visualizacao.setFitHeight(60);
                    visualizacao.setPreserveRatio(true);
                    visualizacao.setSmooth(true);

                    areaImagem.getChildren().add(visualizacao);

                    imagemCarregada = true;
                }

            } catch (Exception erro) {

                erro.printStackTrace();
            }
        }

        if (!imagemCarregada) {

            Label imagemPadrao = new Label(
                categoriaImagem(produto.getCategoria())
            );

            imagemPadrao.setMinWidth(75);
            imagemPadrao.setWrapText(true);
            imagemPadrao.setAlignment(Pos.CENTER);

            imagemPadrao.setStyle(
                "-fx-background-color: #F1EFEC;"
                + "-fx-text-fill: #777777;"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 8;"
                + "-fx-font-size: 11px;"
            );

            areaImagem.getChildren().add(imagemPadrao);
        }

        // Nome e descrição
        VBox informacoes = new VBox(4);

        informacoes.setMinWidth(125);
        informacoes.setPrefWidth(125);
        informacoes.setMaxWidth(125);

        String nomeProduto = produto.getNome() == null
                ? "Sem nome"
                : produto.getNome();

        Label nome = new Label(nomeProduto);

        nome.setMinWidth(125);
        nome.setPrefWidth(125);
        nome.setMaxWidth(125);
        nome.setWrapText(true);

        nome.setStyle(
            "-fx-font-size: 14px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #242328;"
        );

        String descricaoProduto = produto.getDescricao() == null
                || produto.getDescricao().isBlank()
                ? "Produto cadastrado"
                : produto.getDescricao();

        Label descricao = new Label(descricaoProduto);

        descricao.setMinWidth(125);
        descricao.setPrefWidth(125);
        descricao.setMaxWidth(125);
        descricao.setWrapText(true);

        descricao.setStyle(
            "-fx-font-size: 11px;"
            + "-fx-text-fill: #888888;"
        );

        informacoes.getChildren().addAll(nome, descricao);

        // Categoria
        String categoriaProduto = produto.getCategoria() == null
                ? ""
                : produto.getCategoria();

        Label categoria = new Label(
            categoriaProduto.isBlank()
                    ? "Não informada"
                    : categoriaProduto
        );

        categoria.setMinWidth(140);
        categoria.setPrefWidth(140);
        categoria.setMaxWidth(140);
        categoria.setWrapText(true);

        categoria.setStyle(
            "-fx-font-size: 13px;"
            + "-fx-text-fill: #242328;"
        );

        // Preço
        BigDecimal valor = produto.getPreco() == null
                ? BigDecimal.ZERO
                : produto.getPreco();

        Label preco = new Label(formatoMoeda.format(valor));

        preco.setMinWidth(75);
        preco.setPrefWidth(75);
        preco.setMaxWidth(75);

        preco.setStyle(
            "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #242328;"
        );

        // Estoque
        Label estoque = new Label(
            String.valueOf(produto.getEstoque())
        );

        estoque.setMinWidth(65);
        estoque.setPrefWidth(65);
        estoque.setMaxWidth(65);

        estoque.setStyle(
            "-fx-font-size: 14px;"
            + "-fx-text-fill: #242328;"
        );

        // Status
        Label status = new Label(
            produto.isAtivo() ? "Disponível" : "Desativado"
        );

        status.setMinWidth(95);
        status.setPrefWidth(95);
        status.setMaxWidth(95);
        status.setAlignment(Pos.CENTER);

        if (produto.isAtivo()) {

            status.setStyle(
                "-fx-background-color: #DDF5E7;"
                + "-fx-text-fill: #168B50;"
                + "-fx-background-radius: 20;"
                + "-fx-padding: 7;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 12px;"
            );

        } else {

            status.setStyle(
                "-fx-background-color: #EEEEEC;"
                + "-fx-text-fill: #777777;"
                + "-fx-background-radius: 20;"
                + "-fx-padding: 7;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 12px;"
            );
        }

        // Ações
        VBox acoes = new VBox(5);

        acoes.setMinWidth(90);
        acoes.setPrefWidth(90);
        acoes.setMaxWidth(90);
        acoes.setAlignment(Pos.CENTER_LEFT);

        Button botaoEditar = new Button("Editar");

        botaoEditar.setMaxWidth(Double.MAX_VALUE);

        botaoEditar.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-font-size: 13px;"
            + "-fx-text-fill: #242328;"
        );

        botaoEditar.setOnAction(
            event -> editarProduto(produto)
        );

        Button botaoDesativar = new Button(
            produto.isAtivo() ? "Desativar" : "Desativado"
        );

        botaoDesativar.setMaxWidth(Double.MAX_VALUE);

        botaoDesativar.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-font-size: 13px;"
            + "-fx-text-fill: #C62828;"
        );

        botaoDesativar.setDisable(!produto.isAtivo());

        botaoDesativar.setOnAction(
            event -> desativarProduto(produto)
        );

        acoes.getChildren().addAll(
            botaoEditar,
            botaoDesativar
        );

        linha.add(areaImagem, 0, 0);
        linha.add(informacoes, 1, 0);
        linha.add(categoria, 2, 0);
        linha.add(preco, 3, 0);
        linha.add(estoque, 4, 0);
        linha.add(status, 5, 0);
        linha.add(acoes, 6, 0);

        return linha;
    }

    // Localiza a imagem do produto ou utiliza a imagem padrão da categoria
    private Path localizarImagemProduto(Produto produto) {

        // 1. Prioriza a imagem selecionada manualmente
        String imagemCadastrada = produto.getImagem();

        if (imagemCadastrada != null && !imagemCadastrada.isBlank()) {

            Path imagemManual = Paths.get(imagemCadastrada);

            if (Files.exists(imagemManual)) {
                return imagemManual;
            }
        }

        // 2. Identifica a pasta da categoria
        String categoria = normalizarNomeArquivo(
            produto.getCategoria()
        );

        String pastaCategoria;

        switch (categoria) {

            case "hamburgueres":
                pastaCategoria = "hamburgueres";
                break;

            case "acompanhamentos":
                pastaCategoria = "acompanhamentos";
                break;

            case "bebidas":
                pastaCategoria = "bebidas";
                break;

            default:
                return null;
        }

        Path pastaCategoriaImagem = pastaImagens.resolve(pastaCategoria);

        // 3. Procura uma imagem específica pelo nome do produto
        String nomeArquivo = normalizarNomeArquivo(produto.getNome());

        String[] extensoes = {
            ".jpg",
            ".jpeg",
            ".png"
        };

        for (String extensao : extensoes) {

            Path imagemEspecifica = pastaCategoriaImagem.resolve(
                nomeArquivo + extensao
            );

            if (Files.exists(imagemEspecifica)) {
                return imagemEspecifica;
            }
        }

        // 4. Se não encontrar, procura a imagem padrão
        Path imagemPadrao = pastaCategoriaImagem.resolve("padrao.jpg");

        if (Files.exists(imagemPadrao)) {
            return imagemPadrao;
        }

        return null;
    }

    // Normaliza nomes para localizar arquivos mesmo com acentos e espaços
    private String normalizarNomeArquivo(String nome) {

        if (nome == null || nome.isBlank()) {
            return "";
        }

        String nomeNormalizado = Normalizer.normalize(
            nome.trim(),
            Normalizer.Form.NFD
        );

        return nomeNormalizado
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");
    }

    // Texto provisório enquanto o produto não possui imagem
    private String categoriaImagem(String categoria) {

        if (categoria == null) {
            return "Produto";
        }

        switch (categoria.toLowerCase()) {

            case "hambúrgueres":
                return "Hambúrguer";

            case "acompanhamentos":
                return "Acompanhamento";

            case "bebidas":
                return "Bebida";

            default:
                return "Produto";
        }
    }

    // Pesquisa e baixa a imagem sem bloquear a tela
    private void iniciarBuscaImagemAutomatica(
            String nomeProduto,
            String categoriaProduto
    ) {

        Task<Path> tarefa = new Task<>() {

            @Override
            protected Path call() throws Exception {

                return imagemProdutoService.buscarEDownloadImagem(
                    nomeProduto,
                    categoriaProduto
                );
            }
        };

        tarefa.setOnSucceeded(event -> {

            Path imagemBaixada = tarefa.getValue();

            if (imagemBaixada != null) {

                System.out.println(
                    "Imagem automática carregada: " + imagemBaixada
                );

                carregarProdutos();

            } else {

                System.out.println(
                    "Nenhuma imagem encontrada. Mantendo imagem padrão."
                );
            }
        });

        tarefa.setOnFailed(event -> {

            System.err.println(
                "Não foi possível buscar a imagem automaticamente:"
            );

            tarefa.getException().printStackTrace();
        });

        Thread thread = new Thread(tarefa);

        thread.setDaemon(true);

        thread.setName("BuscaImagemProduto");

        thread.start();
    }

    // Salva um produto novo ou atualiza um existente
    private void salvarProduto() {

        String nome = campoNome.getText().trim();

        String descricao = campoDescricao.getText().trim();

        String categoria = campoCategoria.getValue();

        String precoTexto = campoPreco.getText().trim();

        String estoqueTexto = campoEstoque.getText().trim();

        if (nome.isEmpty() || categoria == null
                || precoTexto.isEmpty() || estoqueTexto.isEmpty()) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Campos obrigatórios",
                "Preencha nome, categoria, preço e estoque."
            );

            return;
        }

        try {

            BigDecimal preco = new BigDecimal(
                precoTexto.replace(",", ".")
            );

            int estoque = Integer.parseInt(estoqueTexto);

            boolean novoCadastro = produtoEmEdicaoId == 0;

            boolean buscarImagemAutomaticamente =
                    caminhoImagemSelecionada == null
                    || caminhoImagemSelecionada.isBlank();

            Produto produto = new Produto(
                produtoEmEdicaoId,
                nome,
                descricao,
                categoria,
                preco,
                estoque,
                true
            );

            // Mantém a imagem selecionada manualmente
            produto.setImagem(caminhoImagemSelecionada);

            if (novoCadastro) {

                produtoService.cadastrar(produto);

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Cadastro realizado!",
                    buscarImagemAutomaticamente
                        ? "Produto cadastrado com sucesso. A busca pela imagem está sendo realizada."
                        : "Produto cadastrado com sucesso."
                );

            } else {

                produtoService.atualizar(produto);

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Atualização realizada!",
                    buscarImagemAutomaticamente
                        ? "Produto atualizado com sucesso. A busca pela imagem está sendo realizada."
                        : "Produto atualizado com sucesso."
                );
            }

            // Executa a busca automática quando não existe imagem manual
            if (buscarImagemAutomaticamente) {

                iniciarBuscaImagemAutomatica(nome, categoria);
            }

            limparCampos();

            carregarProdutos();

        } catch (NumberFormatException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Dados inválidos",
                "Digite um preço e uma quantidade válidos."
            );

        } catch (IllegalArgumentException erro) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Validação",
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

    // Carrega os dados do produto no formulário
    private void editarProduto(Produto produto) {

        if (!produto.isAtivo()) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Produto desativado",
                "Este produto não está disponível para edição."
            );

            return;
        }

        produtoEmEdicaoId = produto.getId();

        campoNome.setText(produto.getNome());

        campoDescricao.setText(
            produto.getDescricao() == null
                    ? ""
                    : produto.getDescricao()
        );

        campoCategoria.setValue(produto.getCategoria());

        campoPreco.setText(
            produto.getPreco() == null
                    ? ""
                    : produto.getPreco().toString()
        );

        campoEstoque.setText(
            String.valueOf(produto.getEstoque())
        );

        // Recupera a imagem já cadastrada
        caminhoImagemSelecionada = produto.getImagem();

        if (caminhoImagemSelecionada != null
                && !caminhoImagemSelecionada.isBlank()) {

            String nomeArquivo = Paths.get(
                caminhoImagemSelecionada
            ).getFileName().toString();

            labelImagemSelecionada.setText(
                "Imagem atual: " + nomeArquivo
            );

        } else {

            labelImagemSelecionada.setText(
                "Nenhuma imagem selecionada"
            );
        }

        tituloFormulario.setText("Editar produto");

        botaoSalvar.setText("Atualizar produto");
    }

    // Desativa sem excluir o registro do banco
    private void desativarProduto(Produto produto) {

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacao.setTitle("Desativar produto");

        confirmacao.setHeaderText(null);

        confirmacao.setContentText(
            "Deseja realmente desativar " + produto.getNome() + "?"
        );

        if (confirmacao.showAndWait().orElse(null) != ButtonType.OK) {

            return;
        }

        try {

            produtoService.desativar(produto.getId());

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Produto desativado",
                "O produto foi desativado com sucesso."
            );

            carregarProdutos();

        } catch (SQLException | IllegalArgumentException erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro ao desativar",
                erro.getMessage()
            );
        }
    }

    // Aplica o filtro de categoria
    private void aplicarFiltro(String categoria) {

        filtroCategoria = categoria;

        String estiloAtivo =
            "-fx-background-color: #E63946;"
            + "-fx-text-fill: white;"
            + "-fx-font-size: 16px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 22;";

        String estiloInativo =
            "-fx-background-color: #EEEEEC;"
            + "-fx-text-fill: #242328;"
            + "-fx-font-size: 16px;"
            + "-fx-font-weight: bold;"
            + "-fx-background-radius: 25;"
            + "-fx-padding: 12 22;";

        botaoTodos.setStyle(
            categoria.equals("Todos") ? estiloAtivo : estiloInativo
        );

        botaoHamburgueres.setStyle(
            categoria.equals("Hambúrgueres")
                    ? estiloAtivo
                    : estiloInativo
        );

        botaoAcompanhamentos.setStyle(
            categoria.equals("Acompanhamentos")
                    ? estiloAtivo
                    : estiloInativo
        );

        botaoBebidas.setStyle(
            categoria.equals("Bebidas") ? estiloAtivo : estiloInativo
        );

        atualizarLista();
    }

    // Limpa o formulário e retorna ao modo de cadastro
    private void limparCampos() {

        campoNome.clear();

        campoDescricao.clear();

        campoCategoria.setValue(null);

        campoPreco.clear();

        campoEstoque.clear();

        produtoEmEdicaoId = 0;

        caminhoImagemSelecionada = null;

        labelImagemSelecionada.setText(
            "Nenhuma imagem selecionada"
        );

        tituloFormulario.setText("Novo produto");

        botaoSalvar.setText("Cadastrar produto");
    }

    // Retorna para a tela de login
    private void sair() {

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacao.setTitle("Sair do sistema");

        confirmacao.setHeaderText(null);

        confirmacao.setContentText(
            "Deseja realmente encerrar sua sessão?"
        );

        if (confirmacao.showAndWait().orElse(null) != ButtonType.OK) {

            return;
        }

        try {

            File arquivo = new File("src/view/Login.fxml");

            Parent tela = FXMLLoader.load(
                arquivo.toURI().toURL()
            );

            Scene cena = new Scene(tela);

            Stage janela = (Stage) listaProdutos.getScene().getWindow();

            janela.setTitle("UbiDarpio - Login");

            janela.setScene(cena);

            janela.centerOnScreen();

        } catch (Exception erro) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Erro ao sair",
                "Não foi possível retornar para a tela de login."
            );

            erro.printStackTrace();
        }
    }

    // Abre a tela de Atendimento (botão do menu lateral)
    @FXML
    public void abrirAtendimento() {
        Navegacao.abrirTela(
            listaProdutos,
            "src/view/Atendimento.fxml",
            "UbiDarpio - Atendimento"
        );
    }

    // Abre a tela da cozinha (botão do menu lateral)
    @FXML
    public void abrirUbiChef() {
        Navegacao.abrirTela(
            listaProdutos,
            "src/view/UbiChef.fxml",
            "UbiChef - Cozinha"
        );
    }

    // Exibe mensagens na tela
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensagem) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
