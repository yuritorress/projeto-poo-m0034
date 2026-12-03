package br.edu.poo.m0034.util;

import io.github.cdimascio.dotenv.Dotenv;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Padrão Singleton: existe só UMA instância desta classe no programa todo
public class Conexao {

    private static Conexao instancia;

    private final String url;
    private final String usuario;
    private final String senha;

    // Construtor privado: ninguém de fora consegue fazer "new Conexao()"
    private Conexao() {
        // Usa o .env; se ele não existir, usa o .env.example
        String arquivoEnv = new File(".env").exists() ? ".env" : ".env.example";
        Dotenv dotenv = Dotenv.configure().filename(arquivoEnv).ignoreIfMissing().load();

        String host = obrigatorio(dotenv, "DB_HOST");
        String porta = obrigatorio(dotenv, "DB_PORT");
        String banco = obrigatorio(dotenv, "DB_NAME");
        this.usuario = obrigatorio(dotenv, "DB_USER");
        this.senha = obrigatorio(dotenv, "DB_PASSWORD");

        this.url = "jdbc:mysql://" + host + ":" + porta + "/" + banco
                + "?useSSL=false&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true";
    }

    private static String obrigatorio(Dotenv dotenv, String chave) {
        String valor = dotenv.get(chave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Configuração " + chave
                    + " não encontrada. Crie o arquivo .env a partir do .env.example.");
        }
        return valor;
    }

    public static synchronized Conexao getInstance() {
        if (instancia == null) {
            instancia = new Conexao();
        }
        return instancia;
    }

    // Cada chamada devolve uma conexão nova; quem usa fecha com try-with-resources
    public Connection getConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    // Lê o schema.sql e cria as tabelas, se ainda não existirem
    public void inicializarBanco() throws SQLException, IOException {
        try (InputStream is = Conexao.class.getResourceAsStream("/schema.sql")) {
            if (is == null) {
                throw new IOException("schema.sql não encontrado em src/main/resources.");
            }
            String script = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            try (Connection con = getConexao(); Statement st = con.createStatement()) {
                for (String comando : script.split(";")) {
                    if (!comando.trim().isEmpty()) {
                        st.execute(comando);
                    }
                }
            }
        }
    }
}