package br.edu.poo.m0034.dao;

import br.edu.poo.m0034.model.Cliente;
import br.edu.poo.m0034.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// "implements Crud<Cliente>" = este DAO assina o contrato da interface
public class ClienteDAO implements Crud<Cliente> {

    @Override
    public void inserir(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente (nome, telefone, email, cep, logradouro, bairro, cidade, uf) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // try-with-resources: fecha a conexão sozinho, mesmo se der erro
        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencher(ps, c);
            ps.executeUpdate();

            // Pega o id que o MySQL gerou e guarda no objeto
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT * FROM cliente ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Cliente buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE id = ?";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null; // não achou
    }

    @Override
    public void atualizar(Cliente c) throws SQLException {
        String sql = "UPDATE cliente SET nome = ?, telefone = ?, email = ?, cep = ?, "
                + "logradouro = ?, bairro = ?, cidade = ?, uf = ? WHERE id = ?";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            preencher(ps, c);
            ps.setInt(9, c.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection con = Conexao.getInstance().getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Coloca os dados do objeto nos "?" do SQL (posições 1 a 8)
    private void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getTelefone());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getCep());
        ps.setString(5, c.getLogradouro());
        ps.setString(6, c.getBairro());
        ps.setString(7, c.getCidade());
        ps.setString(8, c.getUf());
    }

    // Transforma uma linha do banco em um objeto Cliente
    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNome(rs.getString("nome"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setCep(rs.getString("cep"));
        c.setLogradouro(rs.getString("logradouro"));
        c.setBairro(rs.getString("bairro"));
        c.setCidade(rs.getString("cidade"));
        c.setUf(rs.getString("uf"));
        return c;
    }
}