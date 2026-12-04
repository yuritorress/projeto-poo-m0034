package br.edu.poo.m0034.dao;

import br.edu.poo.m0034.model.Pedido;
import br.edu.poo.m0034.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements Crud<Pedido> {

    // JOIN: junta a tabela pedido com cliente para trazer o nome do cliente
    private static final String SELECT_BASE =
            "SELECT p.*, c.nome AS nome_cliente "
            + "FROM pedido p JOIN cliente c ON c.id = p.id_cliente ";

    @Override
    public void inserir(Pedido p) throws SQLException {
        String sql = "INSERT INTO pedido (id_cliente, descricao, valor, status) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdCliente());
            ps.setString(2, p.getDescricao());
            ps.setBigDecimal(3, p.getValor());
            ps.setString(4, p.getStatus());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Pedido> listar() throws SQLException {
        return consultarLista(SELECT_BASE + "ORDER BY p.id", null);
    }

    // Método extra: lista só os pedidos de um cliente
    public List<Pedido> listarPorCliente(int idCliente) throws SQLException {
        return consultarLista(SELECT_BASE + "WHERE p.id_cliente = ? ORDER BY p.id", idCliente);
    }

    @Override
    public Pedido buscarPorId(int id) throws SQLException {
        List<Pedido> lista = consultarLista(SELECT_BASE + "WHERE p.id = ?", id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public void atualizar(Pedido p) throws SQLException {
        String sql = "UPDATE pedido SET id_cliente = ?, descricao = ?, valor = ?, status = ? WHERE id = ?";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getIdCliente());
            ps.setString(2, p.getDescricao());
            ps.setBigDecimal(3, p.getValor());
            ps.setString(4, p.getStatus());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM pedido WHERE id = ?";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Executa um SELECT (com ou sem parâmetro) e devolve a lista de pedidos
    private List<Pedido> consultarLista(String sql, Integer parametro) throws SQLException {
        List<Pedido> lista = new ArrayList<>();

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setNomeCliente(rs.getString("nome_cliente"));
        p.setDescricao(rs.getString("descricao"));
        p.setValor(rs.getBigDecimal("valor"));
        p.setStatus(rs.getString("status"));

        Timestamp data = rs.getTimestamp("data_pedido");
        if (data != null) {
            p.setDataPedido(data.toLocalDateTime());
        }
        return p;
    }
}