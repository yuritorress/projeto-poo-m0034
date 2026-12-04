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

            // CEP real: a API deve preencher o endereço
            Cliente c = new Cliente("Carlos Lima", "(81) 97777-6666", "carlos@email.com", "01001-000");
            service.preencherEndereco(c);
            service.cadastrar(c);
            System.out.println("Salvo: " + service.buscar(c.getId()));

            // CEP com formato válido, mas que não existe
            try {
                service.preencherEndereco(new Cliente("Teste", "81999990000", "t@t.com", "99999-999"));
            } catch (ValidacaoException e) {
                System.out.println("Erro esperado: " + e.getMessage());
            }

            // CEP com formato inválido
            try {
                service.preencherEndereco(new Cliente("Teste", "81999990000", "t@t.com", "123"));
            } catch (ValidacaoException e) {
                System.out.println("Erro esperado: " + e.getMessage());
            }

            // Limpeza
            service.excluir(c.getId());

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}