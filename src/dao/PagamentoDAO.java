
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import model.Pagamento;

public class PagamentoDAO {

    // CADASTRAR PAGAMENTO
    // Recebe a conexão de fora para fazer parte da mesma transação do pedido.
    public void cadastrar(Connection conexao, Pagamento pagamento)
            throws SQLException {

        String sql = """
            INSERT INTO pagamentos
            (pedido_id, forma_pagamento, valor, status)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, pagamento.getPedidoId());
            comando.setString(2, pagamento.getFormaPagamento());
            comando.setBigDecimal(3, pagamento.getValor());
            comando.setString(4, pagamento.getStatus());

            comando.executeUpdate();
        }
    }
}
