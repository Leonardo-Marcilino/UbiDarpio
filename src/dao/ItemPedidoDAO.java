
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import config.ConexaoDB;
import model.ItemPedido;

public class ItemPedidoDAO {

    public void cadastrar(ItemPedido item) throws SQLException {
        try (Connection conexao = ConexaoDB.conectar()) {
            cadastrar(conexao, item);
        }
    }

    public void cadastrar(Connection conexao, ItemPedido item)
            throws SQLException {

        String sql = """
            INSERT INTO itens_pedido
            (pedido_id, produto_id, quantidade, preco_unitario)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, item.getPedidoId());
            comando.setInt(2, item.getProdutoId());
            comando.setInt(3, item.getQuantidade());
            comando.setBigDecimal(4, item.getPrecoUnitario());

            comando.executeUpdate();
        }
    }

    // LISTAR OS ITENS DE UM PEDIDO, JÁ COM O NOME DO PRODUTO
    // O JOIN junta itens_pedido com produtos para pegar o nome.
    public List<ItemPedido> listarPorPedido(int pedidoId)
            throws SQLException {

        List<ItemPedido> itens = new ArrayList<>();

        String sql = """
            SELECT i.pedido_id, i.produto_id, i.quantidade,
                   i.preco_unitario, p.nome AS nome_produto
            FROM itens_pedido i
            JOIN produtos p ON p.id = i.produto_id
            WHERE i.pedido_id = ?
        """;

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, pedidoId);

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {

                    ItemPedido item = new ItemPedido();

                    item.setPedidoId(resultado.getInt("pedido_id"));
                    item.setProdutoId(resultado.getInt("produto_id"));
                    item.setQuantidade(resultado.getInt("quantidade"));
                    item.setPrecoUnitario(
                        resultado.getBigDecimal("preco_unitario")
                    );
                    item.setNomeProduto(resultado.getString("nome_produto"));

                    itens.add(item);
                }
            }
        }

        return itens;
    }
}
