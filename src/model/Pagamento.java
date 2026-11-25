
package model;

import java.math.BigDecimal;

// Representa uma linha da tabela "pagamentos" (criada pelo time).
// A coluna data_pagamento é preenchida sozinha pelo banco.
public class Pagamento {

    private int id;
    private int pedidoId;
    private String formaPagamento; // PIX, CARTAO ou DINHEIRO
    private BigDecimal valor;
    private String status;         // PENDENTE, APROVADO, RECUSADO ou ESTORNADO

    public Pagamento() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(int pedidoId) {
        this.pedidoId = pedidoId;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
