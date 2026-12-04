package br.edu.poo.m0034.service;

import br.edu.poo.m0034.dao.ClienteDAO;
import br.edu.poo.m0034.model.Cliente;
import br.edu.poo.m0034.util.ValidacaoException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import br.edu.poo.m0034.api.ConsultaCepTask;
import br.edu.poo.m0034.api.Endereco;
public class ClienteService {

    private final ClienteDAO dao = new ClienteDAO();

    public void cadastrar(Cliente c) throws ValidacaoException, SQLException {
        c.validar();
        dao.inserir(c);
    }

    public List<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    public Cliente buscar(int id) throws ValidacaoException, SQLException {
        Cliente c = dao.buscarPorId(id);
        if (c == null) {
            throw new ValidacaoException("Cliente #" + id + " não encontrado.");
        }
        return c;
    }

    public void atualizar(Cliente c) throws ValidacaoException, SQLException {
        c.validar();
        buscar(c.getId()); // garante que o cliente existe
        dao.atualizar(c);
    }

    public void excluir(int id) throws ValidacaoException, SQLException {
        buscar(id); // garante que o cliente existe
        try {
            dao.deletar(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            // Acontece quando o cliente ainda tem pedidos ligados a ele
            throw new ValidacaoException("Não é possível excluir: este cliente possui pedidos.");
        }
    }

        // Consulta o CEP em uma Thread e preenche o endereço do cliente
    public void preencherEndereco(Cliente c) throws ValidacaoException {
        ConsultaCepTask tarefa = new ConsultaCepTask(c.getCep());
        Thread thread = new Thread(tarefa);
        thread.start();

        System.out.print("Consultando CEP");
        try {
            while (thread.isAlive()) {
                System.out.print(".");
                Thread.sleep(300);
            }
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidacaoException("Consulta de CEP interrompida.");
        }
        System.out.println();

        if (tarefa.getErro() != null) {
            throw tarefa.getErro();
        }

        Endereco e = tarefa.getEndereco();
        c.setLogradouro(e.getLogradouro());
        c.setBairro(e.getBairro());
        c.setCidade(e.getLocalidade());
        c.setUf(e.getUf());
    }
}
