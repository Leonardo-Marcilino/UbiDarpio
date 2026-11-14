
package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import config.ConexaoDB;
import dao.ItemPedidoDAO;
import dao.PedidoDAO;
import model.ItemPedido;
import model.Pedido;

public class PedidoService {

    private final PedidoDAO pedidoDAO;
    private final ItemPedidoDAO itemPedidoDAO;

    public PedidoService() {
        this.pedidoDAO = new PedidoDAO();
        this.itemPedidoDAO = new ItemPedidoDAO();
    }

    public int cadastrar(Pedido pedido, List<ItemPedido> itens)
            throws SQLException {

        validarPedido(pedido, itens);

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemPedido item : itens) {
            validarItem(item);
            valorTotal = valorTotal.add(item.calcularSubtotal());
        }

        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus("PENDENTE");
        pedido.setValorTotal(valorTotal);

        try (Connection conexao = ConexaoDB.conectar()) {

            conexao.setAutoCommit(false);

            try {
                int pedidoId = pedidoDAO.cadastrar(conexao, pedido);

                for (ItemPedido item : itens) {
                    item.setPedidoId(pedidoId);
                    itemPedidoDAO.cadastrar(conexao, item);
                }

                conexao.commit();

                return pedidoId;

            } catch (SQLException | RuntimeException erro) {

                try {
                    conexao.rollback();
                } catch (SQLException erroRollback) {
                    erro.addSuppressed(erroRollback);
                }

                throw erro;
            }
        }
    }

    private void validarPedido(Pedido pedido, List<ItemPedido> itens) {

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não informado.");
        }

        if (pedido.getUsuarioId() <= 0) {
            throw new IllegalArgumentException(
                "Informe o usuário responsável pelo pedido."
            );
        }

        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException(
                "Adicione pelo menos um produto ao pedido."
            );
        }
    }

    private void validarItem(ItemPedido item) {

        if (item == null) {
            throw new IllegalArgumentException("Item não informado.");
        }

        if (item.getProdutoId() <= 0) {
            throw new IllegalArgumentException("Produto inválido.");
        }

        if (item.getQuantidade() <= 0) {
            throw new IllegalArgumentException(
                "A quantidade precisa ser maior que zero."
            );
        }

        if (item.getPrecoUnitario() == null
                || item.getPrecoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço inválido.");
        }
    }
}
