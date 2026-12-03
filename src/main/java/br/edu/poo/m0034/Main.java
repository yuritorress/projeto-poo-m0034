package br.edu.poo.m0034;

import br.edu.poo.m0034.model.Cliente;
import br.edu.poo.m0034.service.ClienteService;
import br.edu.poo.m0034.util.Conexao;
import br.edu.poo.m0034.util.ValidacaoException;

public class Main {

    public static void main(String[] args) {
        try {
            Conexao.getInstance().inicializarBanco();
            ClienteService service = new ClienteService();

            // CREATE
            Cliente c = new Cliente("Maria Silva", "(81) 99999-8888", "maria@email.com", "50030-230");
            service.cadastrar(c);
            System.out.println("Inserido: " + c);

            // READ
            System.out.println("--- Lista ---");
            service.listar().forEach(System.out::println);

            // UPDATE
            c.setNome("Maria Souza");
            service.atualizar(c);
            System.out.println("Atualizado: " + service.buscar(c.getId()));

            // DELETE
            service.excluir(c.getId());
            System.out.println("Excluído. Total de clientes: " + service.listar().size());

            // VALIDAÇÃO (precisa dar erro de propósito)
            try {
                service.cadastrar(new Cliente("A", "123", "x", "1"));
            } catch (ValidacaoException e) {
                System.out.println("Validação OK: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}