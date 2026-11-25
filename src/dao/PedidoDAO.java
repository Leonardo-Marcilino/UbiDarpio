
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import config.ConexaoDB;
import model.Pedido;

public class PedidoDAO {

    public int cadastrar(Pedido pedido) throws SQLException {
        try (Connection conexao = ConexaoDB.conectar()) {
            return cadastrar(conexao, pedido);
        }
    }

    // CADASTRAR PEDIDO (usa a conexão recebida para fazer parte da transação)
    public int cadastrar(Connection conexao, Pedido pedido)
            throws SQLException {

        String sql = """
            INSERT INTO pedidos
            (usuario_id, data_pedido, status, valor_total,
             nome_cliente, observacao)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement comando = conexao.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setInt(1, pedido.getUsuarioId());
            comando.setTimestamp(2,
                    Timestamp.valueOf(pedido.getDataPedido()));
            comando.setString(3, pedido.getStatus());
            comando.setBigDecimal(4, pedido.getValorTotal());
            comando.setString(5, pedido.getNomeCliente());
            comando.setString(6, pedido.getObservacao());

            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível gerar o ID do pedido.");
    }

    // LISTAR TODOS OS PEDIDOS
    public List<Pedido> listarTodos() throws SQLException {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = "SELECT * FROM pedidos ORDER BY id DESC";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                pedidos.add(mapearPedido(resultado));
            }
        }

        return pedidos;
    }

    // LISTAR PEDIDOS DE UM STATUS (usado pelo UbiChef)
    // O mais antigo aparece primeiro, porque a cozinha atende por ordem de chegada.
    public List<Pedido> listarPorStatus(String status) throws SQLException {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = "SELECT * FROM pedidos WHERE status = ? ORDER BY id ASC";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, status);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    pedidos.add(mapearPedido(resultado));
                }
            }
        }

        return pedidos;
    }

    // BUSCAR PEDIDO POR ID
    public Pedido buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM pedidos WHERE id = ?";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return mapearPedido(resultado);
                }
            }
        }

        return null;
    }

    // ATUALIZAR SÓ O STATUS DO PEDIDO
    public void atualizarStatus(int id, String novoStatus)
            throws SQLException {

        String sql = "UPDATE pedidos SET status = ? WHERE id = ?";

        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, novoStatus);
            comando.setInt(2, id);

            comando.executeUpdate();
        }
    }

    // CONVERTER RESULTADO DO MYSQL EM OBJETO JAVA
    private Pedido mapearPedido(ResultSet resultado) throws SQLException {

        Pedido pedido = new Pedido();

        pedido.setId(resultado.getInt("id"));
        pedido.setUsuarioId(resultado.getInt("usuario_id"));
        pedido.setDataPedido(
            resultado.getTimestamp("data_pedido").toLocalDateTime()
        );
        pedido.setStatus(resultado.getString("status"));
        pedido.setValorTotal(resultado.getBigDecimal("valor_total"));
        pedido.setNomeCliente(resultado.getString("nome_cliente"));
        pedido.setObservacao(resultado.getString("observacao"));

        return pedido;
    }
}
