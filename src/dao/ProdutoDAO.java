
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import config.ConexaoDB;
import model.Produto;

public class ProdutoDAO {

    // CADASTRAR PRODUTO
    public void cadastrar(Produto produto) throws SQLException {

        String sql = """
            INSERT INTO produtos
            (nome, descricao, categoria, preco, estoque, ativo, imagem)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, produto.getNome());
            comando.setString(2, produto.getDescricao());
            comando.setString(3, produto.getCategoria());
            comando.setBigDecimal(4, produto.getPreco());
            comando.setInt(5, produto.getEstoque());
            comando.setBoolean(6, produto.isAtivo());
            comando.setString(7, produto.getImagem());

            comando.executeUpdate();
        }
    }

    // LISTAR TODOS OS PRODUTOS
    public List<Produto> listarTodos() throws SQLException {

        List<Produto> produtos = new ArrayList<>();

        String sql = "SELECT * FROM produtos ORDER BY id DESC";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                produtos.add(mapearProduto(resultado));
            }
        }

        return produtos;
    }

    // BUSCAR PRODUTO POR ID
    public Produto buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM produtos WHERE id = ?";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return mapearProduto(resultado);
                }
            }
        }

        return null;
    }

    // ATUALIZAR PRODUTO
    public void atualizar(Produto produto) throws SQLException {

        String sql = """
            UPDATE produtos
            SET nome = ?, descricao = ?, categoria = ?,
                preco = ?, estoque = ?, ativo = ?, imagem = ?
            WHERE id = ?
        """;

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, produto.getNome());
            comando.setString(2, produto.getDescricao());
            comando.setString(3, produto.getCategoria());
            comando.setBigDecimal(4, produto.getPreco());
            comando.setInt(5, produto.getEstoque());
            comando.setBoolean(6, produto.isAtivo());
            comando.setString(7, produto.getImagem());
            comando.setInt(8, produto.getId());

            comando.executeUpdate();
        }
    }

    // EXCLUIR PRODUTO
    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM produtos WHERE id = ?";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            comando.executeUpdate();
        }
    }

    // CONVERTER RESULTADO DO MYSQL EM OBJETO JAVA
    private Produto mapearProduto(ResultSet resultado)
            throws SQLException {

        Produto produto = new Produto();

        produto.setId(resultado.getInt("id"));
        produto.setNome(resultado.getString("nome"));
        produto.setDescricao(resultado.getString("descricao"));
        produto.setCategoria(resultado.getString("categoria"));
        produto.setPreco(resultado.getBigDecimal("preco"));
        produto.setEstoque(resultado.getInt("estoque"));
        produto.setAtivo(resultado.getBoolean("ativo"));
        produto.setImagem(resultado.getString("imagem"));

        return produto;
    }
}
