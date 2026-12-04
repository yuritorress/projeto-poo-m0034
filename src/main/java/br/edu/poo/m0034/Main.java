package br.edu.poo.m0034;

import br.edu.poo.m0034.model.Cliente;
import br.edu.poo.m0034.model.Pedido;
import br.edu.poo.m0034.service.ClienteService;
import br.edu.poo.m0034.service.PedidoService;
import br.edu.poo.m0034.util.Conexao;
import br.edu.poo.m0034.util.ValidacaoException;
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {
        try {
            Conexao.getInstance().inicializarBanco();
            ClienteService clientes = new ClienteService();
            PedidoService pedidos = new PedidoService();

            Cliente c = new Cliente("João Pereira", "(81) 98888-7777", "joao@email.com", "50030-230");
            clientes.cadastrar(c);

            // CREATE
            Pedido p = new Pedido(c.getId(), "2 pizzas grandes de calabresa", new BigDecimal("89.90"));
            pedidos.cadastrar(p);
            System.out.println("Inserido: " + pedidos.buscar(p.getId()));

            // READ
            System.out.println("--- Todos os pedidos ---");
            pedidos.listar().forEach(System.out::println);
            System.out.println("--- Pedidos do cliente " + c.getNome() + " ---");
            pedidos.listarPorCliente(c.getId()).forEach(System.out::println);

            // UPDATE
            p.setStatus("EM_PREPARO");
            p.setValor(new BigDecimal("94.90"));
            pedidos.atualizar(p);
            System.out.println("Atualizado: " + pedidos.buscar(p.getId()));

            // REGRA: cliente com pedido não pode ser excluído
            try {
                clientes.excluir(c.getId());
            } catch (ValidacaoException e) {
                System.out.println("Proteção OK: " + e.getMessage());
            }

            // REGRA: pedido precisa de cliente existente
            try {
                pedidos.cadastrar(new Pedido(9999, "Teste", BigDecimal.TEN));
            } catch (ValidacaoException e) {
                System.out.println("Validação OK: " + e.getMessage());
            }

            // REGRA: valor maior que zero
            try {
                pedidos.cadastrar(new Pedido(c.getId(), "Suco de laranja", BigDecimal.ZERO));
            } catch (ValidacaoException e) {
                System.out.println("Validação OK: " + e.getMessage());
            }

            // DELETE (primeiro o pedido, depois o cliente)
            pedidos.excluir(p.getId());
            clientes.excluir(c.getId());
            System.out.println("Limpeza feita. Pedidos: " + pedidos.listar().size()
                    + " | Clientes: " + clientes.listar().size());

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}