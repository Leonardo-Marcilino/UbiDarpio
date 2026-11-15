
package service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import dao.ProdutoDAO;
import model.Produto;

public class ProdutoService {

    private final ProdutoDAO produtoDAO;

    public ProdutoService() {
        this.produtoDAO = new ProdutoDAO();
    }

    // Cadastra um novo produto
    public void cadastrar(Produto produto) throws SQLException {

        validarProduto(produto);

        produto.setNome(produto.getNome().trim());
        produto.setDescricao(
            produto.getDescricao() == null ? "" : produto.getDescricao().trim()
        );
        produto.setCategoria(produto.getCategoria().trim());
        produto.setAtivo(true);

        produtoDAO.cadastrar(produto);
    }

    // Lista todos os produtos
    public List<Produto> listarTodos() throws SQLException {
        return produtoDAO.listarTodos();
    }

    // Busca um produto pelo ID
    public Produto buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("ID do produto inválido.");
        }

        return produtoDAO.buscarPorId(id);
    }

    // Atualiza um produto existente
    public void atualizar(Produto produto) throws SQLException {

        validarProduto(produto);

        if (produto.getId() <= 0) {
            throw new IllegalArgumentException("ID do produto inválido.");
        }

        produto.setNome(produto.getNome().trim());
        produto.setDescricao(
            produto.getDescricao() == null ? "" : produto.getDescricao().trim()
        );
        produto.setCategoria(produto.getCategoria().trim());

        produtoDAO.atualizar(produto);
    }

    // Desativa um produto sem apagar seu histórico
    public void desativar(int id) throws SQLException {

        Produto produto = buscarPorId(id);

        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }

        produto.setAtivo(false);
        produtoDAO.atualizar(produto);
    }

    // Valida os dados antes de acessar o banco
    private void validarProduto(Produto produto) {

        if (produto == null) {
            throw new IllegalArgumentException("Produto não informado.");
        }

        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }

        if (produto.getCategoria() == null
                || produto.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Selecione uma categoria.");
        }

        BigDecimal preco = produto.getPreco();

        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "O preço precisa ser maior que zero."
            );
        }

        if (produto.getEstoque() < 0) {
            throw new IllegalArgumentException(
                "O estoque não pode ser negativo."
            );
        }
    }
}
