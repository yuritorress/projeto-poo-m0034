package br.edu.poo.m0034;

import br.edu.poo.m0034.util.Conexao;
import java.sql.Connection;

public class Main {

    public static void main(String[] args) {
        try {
            Conexao.getInstance().inicializarBanco();
            try (Connection con = Conexao.getInstance().getConexao()) {
                System.out.println("Conexão OK com o banco: " + con.getCatalog());
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}