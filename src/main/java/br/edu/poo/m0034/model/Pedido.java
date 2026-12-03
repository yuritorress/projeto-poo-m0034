package br.edu.poo.m0034.model;

import br.edu.poo.m0034.util.ValidacaoException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pedido extends Entidade {

    private static final long serialVersionUID = 1L;

    // Array com os status permitidos (assuntos: arrays e final)
    public static final String[] STATUS_VALIDOS = {
        "PENDENTE", "EM_PREPARO", "SAIU_PARA_ENTREGA", "ENTREGUE", "CANCELADO"
    };

    private int idCliente;
    private String nomeCliente; // usado só para mostrar na listagem
    private String descricao;
    private BigDecimal valor;
    private String status = STATUS_VALIDOS[0];
    private LocalDateTime dataPedido;

    public Pedido() {
    }

    public Pedido(int idCliente, String descricao, BigDecimal valor) {
        this.idCliente = idCliente;
        setDescricao(descricao);
        this.valor = valor;
    }

    @Override
    public void validar() throws ValidacaoException {
        if (idCliente <= 0) {
            throw new ValidacaoException("O pedido precisa estar ligado a um cliente.");
        }
        if (descricao == null || descricao.trim().length() < 3) {
            throw new ValidacaoException("Descrição é obrigatória (mínimo 3 letras).");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("O valor do pedido deve ser maior que zero.");
        }
        if (!statusEhValido(status)) {
            throw new ValidacaoException("Status inválido.");
        }
    }

    public static boolean statusEhValido(String status) {
        for (String s : STATUS_VALIDOS) {
            if (s.equals(status)) {
                return true;
            }
        }
        return false;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao == null ? null : descricao.trim();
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

    public LocalDateTime getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDateTime dataPedido) {
        this.dataPedido = dataPedido;
    }

    @Override
    public String toString() {
        return "Pedido #" + getId() + " | Cliente: "
                + (nomeCliente != null ? nomeCliente : "#" + idCliente)
                + " | " + descricao + " | R$ " + valor + " | " + status
                + " | " + dataPedido;
    }
}