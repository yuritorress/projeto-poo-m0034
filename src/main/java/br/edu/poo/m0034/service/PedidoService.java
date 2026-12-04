package br.edu.poo.m0034.service;

import br.edu.poo.m0034.dao.ClienteDAO;
import br.edu.poo.m0034.dao.PedidoDAO;
import br.edu.poo.m0034.model.Pedido;
import br.edu.poo.m0034.util.ValidacaoException;
import java.sql.SQLException;
import java.util.List;

public class PedidoService {

    private final PedidoDAO dao = new PedidoDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();

    public void cadastrar(Pedido p) throws ValidacaoException, SQLException {
        p.validar();
        verificarCliente(p.getIdCliente());
        dao.inserir(p);
    }

    public List<Pedido> listar() throws SQLException {
        return dao.listar();
    }

    public List<Pedido> listarPorCliente(int idCliente) throws ValidacaoException, SQLException {
        verificarCliente(idCliente);
        return dao.listarPorCliente(idCliente);
    }

    public Pedido buscar(int id) throws ValidacaoException, SQLException {
        Pedido p = dao.buscarPorId(id);
        if (p == null) {
            throw new ValidacaoException("Pedido #" + id + " não encontrado.");
        }
        return p;
    }

    public void atualizar(Pedido p) throws ValidacaoException, SQLException {
        p.validar();
        buscar(p.getId()); // garante que o pedido existe
        verificarCliente(p.getIdCliente());
        dao.atualizar(p);
    }

    public void excluir(int id) throws ValidacaoException, SQLException {
        buscar(id); // garante que o pedido existe
        dao.deletar(id);
    }

    // Regra de negócio: não existe pedido sem cliente
    private void verificarCliente(int idCliente) throws ValidacaoException, SQLException {
        if (clienteDao.buscarPorId(idCliente) == null) {
            throw new ValidacaoException("Cliente #" + idCliente + " não existe.");
        }
    }
}