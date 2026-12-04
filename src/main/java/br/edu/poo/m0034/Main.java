package br.edu.poo.m0034;

import br.edu.poo.m0034.model.Cliente;
import br.edu.poo.m0034.model.Entidade;
import br.edu.poo.m0034.model.Pedido;
import br.edu.poo.m0034.service.ClienteService;
import br.edu.poo.m0034.service.PedidoService;
import br.edu.poo.m0034.util.BackupPedidos;
import br.edu.poo.m0034.util.Conexao;
import br.edu.poo.m0034.util.Entrada;
import br.edu.poo.m0034.util.ValidacaoException;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class Main {

    private static final ClienteService CLIENTES = new ClienteService();
    private static final PedidoService PEDIDOS = new PedidoService();

    public static void main(String[] args) {
        try {
            Conexao.getInstance().inicializarBanco();
        } catch (Exception e) {
            System.out.println("Não foi possível conectar ao banco: " + e.getMessage());
            System.out.println("Verifique se o MySQL está rodando e se o arquivo .env está correto.");
            return;
        }

        int opcao;
        try {
            do {
                System.out.println("\n===== DELIVERY =====");
                System.out.println("1 - Clientes");
                System.out.println("2 - Pedidos");
                System.out.println("3 - Backup de pedidos");
                System.out.println("0 - Sair");
                opcao = Entrada.lerOpcao("Escolha: ", 0, 3);

                switch (opcao) {
                    case 1:
                        menuClientes();
                        break;
                    case 2:
                        menuPedidos();
                        break;
                    case 3:
                        menuBackup();
                        break;
                    default:
                        break;
                }
            } while (opcao != 0);
        } finally {
            System.out.println("Sistema encerrado.");
        }
    }

    // ===================== CLIENTES =====================

    private static void menuClientes() {
        int opcao;
        do {
            System.out.println("\n--- CLIENTES ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Atualizar");
            System.out.println("4 - Excluir");
            System.out.println("0 - Voltar");
            opcao = Entrada.lerOpcao("Escolha: ", 0, 4);

            try {
                switch (opcao) {
                    case 1:
                        cadastrarCliente();
                        break;
                    case 2:
                        imprimirLista(CLIENTES.listar());
                        break;
                    case 3:
                        atualizarCliente();
                        break;
                    case 4:
                        excluirCliente();
                        break;
                    default:
                        break;
                }
            } catch (ValidacaoException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void cadastrarCliente() throws ValidacaoException, SQLException {
        System.out.println("\n-- Novo cliente --");
        String nome = Entrada.lerTexto("Nome: ");
        String telefone = Entrada.lerTexto("Telefone (com DDD): ");
        String email = Entrada.lerTexto("E-mail: ");
        String cep = Entrada.lerTexto("CEP: ");

        Cliente c = new Cliente(nome, telefone, email, cep);
        c.validar();                    // valida antes de gastar uma consulta na API
        CLIENTES.preencherEndereco(c);  // ViaCEP, em uma Thread
        CLIENTES.cadastrar(c);
        System.out.println("Cliente cadastrado!\n" + c);
    }

    private static void atualizarCliente() throws ValidacaoException, SQLException {
        int id = Entrada.lerInt("ID do cliente: ");
        Cliente c = CLIENTES.buscar(id);
        System.out.println("Atual: " + c);
        System.out.println("Pressione Enter para manter o valor atual.");

        c.setNome(Entrada.lerTextoOpcional("Nome", c.getNome()));
        c.setTelefone(Entrada.lerTextoOpcional("Telefone", c.getTelefone()));
        c.setEmail(Entrada.lerTextoOpcional("E-mail", c.getEmail()));

        String cepAntigo = c.getCep();
        c.setCep(Entrada.lerTextoOpcional("CEP", c.getCep()));

        c.validar();
        if (!c.getCep().equals(cepAntigo)) {
            CLIENTES.preencherEndereco(c); // CEP mudou: busca o endereço de novo
        }
        CLIENTES.atualizar(c);
        System.out.println("Cliente atualizado!\n" + c);
    }

    private static void excluirCliente() throws ValidacaoException, SQLException {
        int id = Entrada.lerInt("ID do cliente: ");
        Cliente c = CLIENTES.buscar(id);
        System.out.println(c);

        if (Entrada.confirmar("Confirma a exclusão? (s/n): ")) {
            CLIENTES.excluir(id);
            System.out.println("Cliente excluído.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    // ===================== PEDIDOS =====================

    private static void menuPedidos() {
        int opcao;
        do {
            System.out.println("\n--- PEDIDOS ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar todos");
            System.out.println("3 - Listar por cliente");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Excluir");
            System.out.println("0 - Voltar");
            opcao = Entrada.lerOpcao("Escolha: ", 0, 5);

            try {
                switch (opcao) {
                    case 1:
                        cadastrarPedido();
                        break;
                    case 2:
                        imprimirLista(PEDIDOS.listar());
                        break;
                    case 3:
                        int idCliente = Entrada.lerInt("ID do cliente: ");
                        imprimirLista(PEDIDOS.listarPorCliente(idCliente));
                        break;
                    case 4:
                        atualizarPedido();
                        break;
                    case 5:
                        excluirPedido();
                        break;
                    default:
                        break;
                }
            } catch (ValidacaoException e) {
                System.out.println("Atenção: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void cadastrarPedido() throws ValidacaoException, SQLException {
        System.out.println("\n-- Novo pedido --");
        imprimirLista(CLIENTES.listar());

        int idCliente = Entrada.lerInt("ID do cliente: ");
        String descricao = Entrada.lerTexto("Descrição: ");
        BigDecimal valor = Entrada.lerDecimal("Valor (R$): ");

        Pedido p = new Pedido(idCliente, descricao, valor);
        PEDIDOS.cadastrar(p);
        System.out.println("Pedido cadastrado!\n" + PEDIDOS.buscar(p.getId()));
    }

    private static void atualizarPedido() throws ValidacaoException, SQLException {
        int id = Entrada.lerInt("ID do pedido: ");
        Pedido p = PEDIDOS.buscar(id);
        System.out.println("Atual: " + p);
        System.out.println("Pressione Enter para manter o valor atual.");

        p.setDescricao(Entrada.lerTextoOpcional("Descrição", p.getDescricao()));
        p.setValor(Entrada.lerDecimalOpcional("Valor", p.getValor()));

        // Mostra os status usando o array da classe Pedido
        System.out.println("Status disponíveis:");
        for (int i = 0; i < Pedido.STATUS_VALIDOS.length; i++) {
            System.out.println((i + 1) + " - " + Pedido.STATUS_VALIDOS[i]);
        }
        int opcaoStatus = Entrada.lerOpcao("Novo status (0 = manter): ", 0, Pedido.STATUS_VALIDOS.length);
        if (opcaoStatus > 0) {
            p.setStatus(Pedido.STATUS_VALIDOS[opcaoStatus - 1]);
        }

        PEDIDOS.atualizar(p);
        System.out.println("Pedido atualizado!\n" + PEDIDOS.buscar(id));
    }

    private static void excluirPedido() throws ValidacaoException, SQLException {
        int id = Entrada.lerInt("ID do pedido: ");
        Pedido p = PEDIDOS.buscar(id);
        System.out.println(p);

        if (Entrada.confirmar("Confirma a exclusão? (s/n): ")) {
            PEDIDOS.excluir(id);
            System.out.println("Pedido excluído.");
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    // ===================== BACKUP (SERIALIZAÇÃO) =====================

    private static void menuBackup() {
        System.out.println("\n--- BACKUP DE PEDIDOS ---");
        System.out.println("1 - Exportar pedidos para arquivo");
        System.out.println("2 - Ler arquivo de backup");
        System.out.println("0 - Voltar");
        int opcao = Entrada.lerOpcao("Escolha: ", 0, 2);

        try {
            if (opcao == 1) {
                List<Pedido> pedidos = PEDIDOS.listar();
                BackupPedidos.exportar(pedidos);
                System.out.println(pedidos.size() + " pedido(s) salvos em " + BackupPedidos.ARQUIVO);
            } else if (opcao == 2) {
                if (!BackupPedidos.existe()) {
                    System.out.println("Nenhum backup encontrado. Exporte primeiro.");
                } else {
                    imprimirLista(BackupPedidos.importar());
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erro ao ler/gravar o backup: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    // ===================== AUXILIAR =====================

    // Polimorfismo: serve para Cliente e Pedido, cada um mostra o seu próprio toString()
    private static void imprimirLista(List<? extends Entidade> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }
        for (Entidade e : lista) {
            System.out.println(e);
        }
    }
}