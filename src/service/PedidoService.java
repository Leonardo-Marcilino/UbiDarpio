
package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import config.ConexaoDB;
import dao.ItemPedidoDAO;
import dao.PagamentoDAO;
import dao.PedidoDAO;
import model.ItemPedido;
import model.Pagamento;
import model.Pedido;

public class PedidoService {

    private final PedidoDAO pedidoDAO;
    private final ItemPedidoDAO itemPedidoDAO;
    private final PagamentoDAO pagamentoDAO;

    public PedidoService() {
        this.pedidoDAO = new PedidoDAO();
        this.itemPedidoDAO = new ItemPedidoDAO();
        this.pagamentoDAO = new PagamentoDAO();
    }

    public int cadastrar(Pedido pedido, List<ItemPedido> itens)
            throws SQLException {

        validarPedido(pedido, itens);

        // Se o atendente não digitou o nome, usamos um nome padrão
        if (pedido.getNomeCliente() == null
                || pedido.getNomeCliente().isBlank()) {
            pedido.setNomeCliente("Cliente balcão");
        } else {
            pedido.setNomeCliente(pedido.getNomeCliente().trim());
        }

        // Observação vazia vira null (fica "vazio" no banco)
        if (pedido.getObservacao() == null
                || pedido.getObservacao().isBlank()) {
            pedido.setObservacao(null);
        } else {
            pedido.setObservacao(pedido.getObservacao().trim());
        }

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

                // O atendente só confirma depois de receber,
                // então o pagamento já entra como APROVADO
                Pagamento pagamento = new Pagamento();
                pagamento.setPedidoId(pedidoId);
                pagamento.setFormaPagamento(pedido.getFormaPagamento());
                pagamento.setValor(valorTotal);
                pagamento.setStatus("APROVADO");

                pagamentoDAO.cadastrar(conexao, pagamento);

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

    // Lista os pedidos de um status, já com os itens de cada um
    public List<Pedido> listarPorStatus(String status) throws SQLException {

        List<Pedido> pedidos = pedidoDAO.listarPorStatus(status);

        for (Pedido pedido : pedidos) {
            pedido.setItens(itemPedidoDAO.listarPorPedido(pedido.getId()));
        }

        return pedidos;
    }

    // Diz qual é o próximo status. O pedido só anda UM passo por vez:
    // PENDENTE -> EM_PREPARO -> PRONTO -> FINALIZADO
    // (são os valores do ENUM da coluna pedidos.status)
    public String proximoStatus(String statusAtual) {

        if (statusAtual == null) {
            return null;
        }

        switch (statusAtual) {

            case "PENDENTE":
                return "EM_PREPARO";

            case "EM_PREPARO":
                return "PRONTO";

            case "PRONTO":
                return "FINALIZADO"; // cliente retirou no balcão

            default:
                return null; // FINALIZADO ou CANCELADO não avançam mais
        }
    }

    // Avança o pedido para o próximo status e salva no banco
    public void avancarStatus(Pedido pedido) throws SQLException {

        if (pedido == null || pedido.getId() <= 0) {
            throw new IllegalArgumentException("Pedido inválido.");
        }

        String novoStatus = proximoStatus(pedido.getStatus());

        if (novoStatus == null) {
            throw new IllegalArgumentException(
                "Este pedido já foi finalizado."
            );
        }

        pedidoDAO.atualizarStatus(pedido.getId(), novoStatus);

        pedido.setStatus(novoStatus);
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

        String forma = pedido.getFormaPagamento();

        if (forma == null || !forma.matches("PIX|CARTAO|DINHEIRO")) {
            throw new IllegalArgumentException(
                "Escolha a forma de pagamento: Pix, Cartão ou Dinheiro."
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
