
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
}
