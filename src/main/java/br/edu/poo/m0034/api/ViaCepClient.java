package br.edu.poo.m0034.api;

import br.edu.poo.m0034.util.ValidacaoException;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ViaCepClient {

    private static final String URL_BASE = "https://viacep.com.br/ws/";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final Gson gson = new Gson();

    public Endereco buscar(String cep) throws ValidacaoException {
        String numeros = cep == null ? "" : cep.replaceAll("\\D", "");
        if (!numeros.matches("\\d{8}")) {
            throw new ValidacaoException("CEP deve ter 8 números.");
        }

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + numeros + "/json/"))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString());

            if (resposta.statusCode() != 200) {
                throw new ValidacaoException("Serviço de CEP indisponível (HTTP "
                        + resposta.statusCode() + ").");
            }

            Endereco endereco = gson.fromJson(resposta.body(), Endereco.class);
            if (endereco == null || endereco.isErro()) {
                throw new ValidacaoException("CEP não encontrado.");
            }
            return endereco;

        } catch (IOException e) {
            throw new ValidacaoException("Não foi possível consultar o CEP. Verifique sua internet.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidacaoException("Consulta de CEP interrompida.");
        } catch (JsonSyntaxException e) {
            throw new ValidacaoException("Resposta inesperada do serviço de CEP.");
        }
    }
}